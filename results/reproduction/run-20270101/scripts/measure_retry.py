"""Run experiments/scripts/measure.py unchanged, retrying file operations that Windows denies.

Microsoft Defender and the Search Indexer briefly hold freshly written report files, so
renaming or removing a directory right after writing it can raise PermissionError.
Only those file operations are retried; the measurement itself is the project's code.

Usage (from the repository root): python <this file> <measure.py arguments>
"""

import pathlib
import runpy
import shutil
import sys
import time

ROOT = pathlib.Path.cwd()
TIMEOUT_S = 60.0


def with_retry(operation, *args, **kwargs):
    delay = 0.1
    deadline = time.monotonic() + TIMEOUT_S
    retries = 0
    while True:
        try:
            result = operation(*args, **kwargs)
        except FileNotFoundError:
            if operation is _rmtree and retries:
                return None  # an earlier attempt already removed the tree
            raise
        except PermissionError:
            if time.monotonic() > deadline:
                raise
            retries += 1
            time.sleep(delay)
            delay = min(delay * 2, 2.0)
        else:
            if retries:
                print(f"[retry] {operation.__name__} succeeded after {retries} denial(s)", file=sys.stderr)
            return result


_rename = pathlib.Path.rename
_replace = pathlib.Path.replace
_rmtree = shutil.rmtree


def install():
    pathlib.Path.rename = lambda self, target: with_retry(_rename, self, target)
    pathlib.Path.replace = lambda self, target: with_retry(_replace, self, target)
    shutil.rmtree = lambda *args, **kwargs: with_retry(_rmtree, *args, **kwargs)


if __name__ == "__main__":
    script = ROOT / "experiments/scripts/measure.py"
    install()
    sys.argv = [str(script), *sys.argv[1:]]
    runpy.run_path(str(script), run_name="__main__")
