"""Compare re-measured runs with the frozen M5 data (git tag m5-data-frozen).

Usage (from the repository root): python <this file>
Writes comparison.csv beside the raw/ folder and prints a summary. Exit 1 on any difference.

A run matches when test counts, JaCoCo covered/total and uncovered lines/branches, the number of
mutants and the set of undetected mutants are equal. PIT's bytecode instruction index is left out
of the mutant key (it can change with the javac version) and reported separately.
"""

from collections import Counter
import csv
import json
from pathlib import Path
import subprocess
import sys
import tempfile

ROOT = Path.cwd()
sys.path.insert(0, str(ROOT))
from tools.svv.pit import KEY, alive_mutants, read_suite_results  # noqa: E402

OUT = Path(__file__).resolve().parent.parent
BASE = "m5-data-frozen"
METRICS = ("statement", "branch", "function")


def frozen(path):
    return subprocess.run(["git", "show", f"{BASE}:{path}"], cwd=ROOT, capture_output=True, check=True).stdout


def frozen_alive(record, method, label):
    if "alive" in record["mutation"]:
        return record["mutation"]["alive"]
    with tempfile.TemporaryDirectory() as directory:  # runs measured before mutation.alive existed
        for name in ("mutations.xml", "custom-mutations.json"):
            (Path(directory) / name).write_bytes(frozen(f"results/mutation/{method}/{label}/{name}"))
        return alive_mutants(*read_suite_results(Path(directory)))


def keys(alive, *, with_index):
    """Multiset of mutant identities. A custom mutant's index is its source position, so it always counts."""
    return Counter(
        tuple(str(item[name]) for name in KEY if name != "index" or with_index or item["source"] == "custom")
        for item in alive
    )


def facts(record, alive):
    return {
        "tests": tuple(record["tests"][name] for name in ("passed", "failed", "skipped")),
        **{name: (record["coverage"][name]["covered"], record["coverage"][name]["total"]) for name in METRICS},
        "uncovered": sorted(json.dumps(item, sort_keys=True)
                            for kind in ("lines", "branches") for item in record["uncovered"][kind]),
        "mutants": record["mutation"]["total"],
        "alive": keys(alive, with_index=False),
    }


def main():
    rows, different, index_only = [], [], 0
    for path in sorted((OUT / "raw").glob("*/run-*.json")):
        method, label = path.parent.name, path.stem
        new = json.loads(path.read_text(encoding="utf-8"))
        old = json.loads(frozen(f"results/comparison/raw/{method}/{label}.json"))
        old_alive, new_alive = frozen_alive(old, method, label), new["mutation"]["alive"]
        before, after = facts(old, old_alive), facts(new, new_alive)
        mismatch = [name for name in before if before[name] != after[name]]
        if not mismatch and keys(old_alive, with_index=True) != keys(new_alive, with_index=True):
            index_only += 1
        if mismatch:
            different.append((method, label, mismatch))
        row = {"method": method, "run": label, "match": "no" if mismatch else "yes",
               "differs_in": " ".join(mismatch)}
        for tag, record, alive in (("frozen", old, old_alive), ("new", new, new_alive)):
            row[f"tests_passed_{tag}"] = record["tests"]["passed"]
            for name in METRICS:
                row[f"{name}_{tag}"] = f"{record['coverage'][name]['covered']}/{record['coverage'][name]['total']}"
            row[f"mutants_alive_{tag}"] = f"{len(alive)}/{record['mutation']['total']}"
            row[f"execution_s_{tag}"] = round(record["time"]["execution_s"], 1)
        rows.append(row)
    if not rows:
        print("No re-measured runs found")
        return 1
    with (OUT / "comparison.csv").open("w", encoding="utf-8", newline="") as stream:
        writer = csv.DictWriter(stream, fieldnames=list(rows[0]), lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)
    print(f"{len(rows) - len(different)}/{len(rows)} runs identical to {BASE}; "
          f"{index_only} differ only in PIT instruction index")
    for method, label, mismatch in different:
        print(f"  differs: {method} {label}: {', '.join(mismatch)}")
    return 1 if different else 0


if __name__ == "__main__":
    sys.exit(main())
