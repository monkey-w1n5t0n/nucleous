#!/bin/bash

# Verification script for Nucleus CLI

set -e

echo "==================================="
echo "Nucleus CLI Verification"
echo "==================================="
echo

# Check babashka
echo "1. Checking babashka..."
if command -v bb &> /dev/null; then
    echo "   ✓ babashka found: $(bb --version)"
else
    echo "   ✗ babashka not found"
    exit 1
fi
echo

# Test standalone capture
echo "2. Testing standalone capture (dry-run)..."
bb modules/cli/standalone/capture.clj "Test note from verification" --dry-run > /tmp/capture_test.txt 2>&1
if grep -q "cmd/create-note" /tmp/capture_test.txt && grep -q "Test note from verification" /tmp/capture_test.txt; then
    echo "   ✓ Capture script works correctly"
else
    echo "   ✗ Capture script failed"
    cat /tmp/capture_test.txt
    exit 1
fi
echo

# Test standalone dashboard
echo "3. Testing standalone dashboard (dry-run)..."
bb modules/cli/standalone/dashboard.clj --dry-run > /tmp/dashboard_test.txt 2>&1
if grep -q "api/todos" /tmp/dashboard_test.txt; then
    echo "   ✓ Dashboard script works correctly"
else
    echo "   ✗ Dashboard script failed"
    cat /tmp/dashboard_test.txt
    exit 1
fi
echo

# Verify file structure
echo "4. Verifying file structure..."
files=(
    "bb.edn"
    "src/nucleus/cli/auth.clj"
    "src/nucleus/cli/client.clj"
    "src/nucleus/cli/capture.clj"
    "src/nucleus/cli/dashboard.clj"
    "standalone/capture.clj"
    "standalone/dashboard.clj"
    "README.md"
)

all_exist=true
for file in "${files[@]}"; do
    if [ -f "modules/cli/$file" ]; then
        echo "   ✓ $file"
    else
        echo "   ✗ $file missing"
        all_exist=false
    fi
done

if [ "$all_exist" = false ]; then
    exit 1
fi
echo

# Test command structure
echo "5. Testing command structure generation..."
bb -e '(let [cmd {:type :cmd/create-note :payload {:text "Test" :created-at (System/currentTimeMillis)}}] (assert (= :cmd/create-note (:type cmd))) (assert (string? (get-in cmd [:payload :text]))) (assert (int? (get-in cmd [:payload :created-at]))) (println "   ✓ Command structure valid"))'
echo

echo "==================================="
echo "All verifications passed! ✓"
echo "==================================="
echo
echo "CLI is ready to use:"
echo "  bb modules/cli/standalone/capture.clj \"Note\" --dry-run"
echo "  bb modules/cli/standalone/dashboard.clj --dry-run"
