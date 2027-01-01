"""Re-measure every frozen suite run (coverage + mutation). No LLM is called.

Usage (from the repository root): python <this file> [--jobs 3]
Each successful run's raw JSON is copied to <reproduction dir>/raw/<method>/run-XX.json.
Runs already copied there are skipped, so the command can be repeated to resume.
"""

import argparse
from concurrent.futures import ThreadPoolExecutor, as_completed
import ctypes
from datetime import datetime, timezone
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import threading
import time

ROOT = Path.cwd()
SCRIPTS = Path(__file__).resolve().parent
OUT = SCRIPTS.parent
LOG = OUT / "batch-log.jsonl"
LOCK = threading.Lock()


def sanitize(text):
    for path, mark in ((ROOT, "<REPO_ROOT>"), (Path.home(), "<HOME>")):
        for form in (str(path), path.as_posix(), str(path).replace("\\", "\\\\")):
            text = text.replace(form, mark)
    return text


def measure(method, run, attempt):
    label = f"run-{run:02d}"
    command = [sys.executable, str(SCRIPTS / "measure_retry.py"), "--suite", f"test-suites/{method}/{label}",
               "--method", method, "--run", str(run), "--mutation"]
    started = time.monotonic()
    proc = subprocess.run(command, cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace")
    record = {"method": method, "run": run, "attempt": attempt, "returncode": proc.returncode,
              "duration_s": round(time.monotonic() - started, 1),
              "file_retries": proc.stderr.count("[retry]"),
              "finished_at": datetime.now(timezone.utc).isoformat(timespec="seconds")}
    if proc.returncode == 0:
        target = OUT / "raw" / method / f"{label}.json"
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(ROOT / "results/comparison/raw" / method / f"{label}.json", target)
    else:
        record["error"] = sanitize(proc.stderr or proc.stdout)[-2000:]
    with LOCK, LOG.open("a", encoding="utf-8", newline="\n") as stream:
        stream.write(json.dumps(record, ensure_ascii=False) + "\n")
    return record


def tune_process():
    """Cheaper short-lived Maven JVMs, and a priority that keeps the desktop usable (children inherit both).

    Neither changes what javac, JaCoCo or PIT produce; only wall-clock time.
    """
    os.environ.setdefault("MAVEN_OPTS", "-XX:TieredStopAtLevel=1 -XX:+UseSerialGC")
    if sys.platform == "win32":
        kernel32 = ctypes.windll.kernel32
        kernel32.GetCurrentProcess.restype = ctypes.c_void_p
        kernel32.SetPriorityClass.argtypes = (ctypes.c_void_p, ctypes.c_uint32)
        kernel32.SetPriorityClass(kernel32.GetCurrentProcess(), 0x00004000)  # BELOW_NORMAL_PRIORITY_CLASS


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--jobs", type=int, default=3)
    args = parser.parse_args()
    tune_process()
    frozen = sorted((ROOT / "results/comparison/raw").glob("*/run-*.json"))
    todo = [(path.parent.name, int(path.stem.split("-")[1])) for path in frozen
            if not (OUT / "raw" / path.parent.name / path.name).is_file()]
    print(f"{len(frozen)} frozen runs, {len(todo)} to measure, {args.jobs} in parallel", flush=True)
    failed = []
    with ThreadPoolExecutor(max_workers=args.jobs) as pool:
        futures = [pool.submit(measure, method, run, 1) for method, run in todo]
        for count, future in enumerate(as_completed(futures), 1):
            record = future.result()
            state = "ok" if record["returncode"] == 0 else "FAILED"
            print(f"[{count}/{len(todo)}] {record['method']} run-{record['run']:02d} {state} "
                  f"{record['duration_s']}s retries={record['file_retries']}", flush=True)
            if record["returncode"]:
                failed.append((record["method"], record["run"]))
    for method, run in list(failed):  # one sequential second attempt
        record = measure(method, run, 2)
        print(f"second attempt {method} run-{run:02d}: exit {record['returncode']}", flush=True)
        if record["returncode"] == 0:
            failed.remove((method, run))
    print(f"done: {len(todo) - len(failed)}/{len(todo)} measured, failed={failed}", flush=True)
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
