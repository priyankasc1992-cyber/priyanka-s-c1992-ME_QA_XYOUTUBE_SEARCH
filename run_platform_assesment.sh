SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR" || exit 1

if command -v python3 >/dev/null 2>&1; then
    PYTHON=python3
elif command -v python >/dev/null 2>&1; then
    PYTHON=python
elif command -v py >/dev/null 2>&1; then
    PYTHON=py
else
    echo "Python was not found. Install Python or add python3, python, or py to PATH." >&2
    exit 127
fi

"$PYTHON" assesment/assess.py build/reports/checkstyle/test.xml build/chromedriver.log build/reports/tests/test/testng-results.xml assesment/INSTRUCTIONS.json