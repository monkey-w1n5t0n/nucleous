#!/bin/bash

echo ""
echo "========================================"
echo "Project Nucleus - Structure Verification"
echo "========================================"
echo ""

# Check directory structure
echo "Checking directory structure..."
dirs=(
  "modules/shared/src/nucleus/shared"
  "modules/kernel/src/nucleus/kernel"
  "modules/desktop/src/nucleus/desktop"
  "modules/cli/src/nucleus/cli"
)

for dir in "${dirs[@]}"; do
  if [ -d "$dir" ]; then
    echo "✓ $dir"
  else
    echo "✗ $dir MISSING"
    exit 1
  fi
done

# Check required files
echo ""
echo "Checking required files..."
files=(
  "deps.edn"
  "bb.edn"
  "test_structure.clj"
  "modules/shared/deps.edn"
  "modules/shared/src/nucleus/shared/spec.cljc"
  "modules/kernel/deps.edn"
  "modules/desktop/deps.edn"
  "modules/cli/deps.edn"
)

for file in "${files[@]}"; do
  if [ -f "$file" ]; then
    echo "✓ $file"
  else
    echo "✗ $file MISSING"
    exit 1
  fi
done

echo ""
echo "========================================"
echo "✅ Structure verification passed!"
echo ""
echo "To verify specs, run:"
echo "  clojure -Sdeps '{:paths [\"modules/shared/src\"] :deps {org.clojure/clojure {:mvn/version \"1.12.0\"} org.clojure/spec.alpha {:mvn/version \"0.5.238\"}}}' test_structure.clj"
echo ""
echo "Or use Babashka tasks:"
echo "  bb verify"
echo "========================================"
echo ""
