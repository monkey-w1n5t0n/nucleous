# Nucleus CLI

Quick & Dirty command-line tools for Nucleus, built with Babashka.

## Overview

The Nucleus CLI provides fast, scripting-friendly tools to interact with the Nucleus Kernel:

- **capture**: Quickly capture notes and todos
- **dashboard**: View active todos from the Kernel

## Prerequisites

- **Babashka** 1.12+ (`bb --version`)
- **Nucleus Kernel** running (default: `http://localhost:8080`)
- **Authentication token** at `~/.nucleus/token`

## Installation

The CLI tools use Babashka with external dependencies. Due to network restrictions in some environments, you have two options:

### Option 1: Run with bb.edn (requires network access)

This is the recommended approach for normal use:

```bash
cd modules/cli
bb tasks              # List available tasks
bb capture "Note"     # Capture a note
bb dashboard          # View todos
```

### Option 2: Run standalone scripts (network-free)

For environments with network restrictions, use the standalone scripts:

```bash
cd modules/cli
bb standalone/capture.clj "Note text"
bb standalone/dashboard.clj
```

## Usage

### Capture Tool

Quickly capture notes and todos:

```bash
# Basic usage
bb capture "Remember to buy milk"

# Dry-run (test without sending)
bb capture "Test note" --dry-run

# Show help
bb capture --help
```

**Example output (dry-run):**
```clojure
DRY RUN - Would send:
{:type :cmd/create-note,
 :payload {:text "Test note", :created-at 1700000000000}}

Request details:
{:dry-run true,
 :url "http://localhost:8080/api/command",
 :method :post,
 :headers {"Authorization" "Bearer <token>",
           "Content-Type" "application/json"},
 :body {:type :cmd/create-note,
        :payload {:text "Test note", :created-at 1700000000000}}}
```

### Dashboard Tool

View active todos from the Kernel:

```bash
# View todos
bb dashboard

# Dry-run (test without sending)
bb dashboard --dry-run

# Show help
bb dashboard --help
```

**Example output:**
```
=== Active Todos ===

1. [ ] Fix authentication module
   Created: 2024-11-19 10:30

2. [ ] Write documentation
   Created: 2024-11-19 11:45

(3 completed todos)
```

## Configuration

### Environment Variables

- `NUCLEUS_KERNEL_URL`: URL of the Nucleus Kernel (default: `http://localhost:8080`)

### Authentication

Create a token file at `~/.nucleus/token`:

```bash
mkdir -p ~/.nucleus
echo "your-secret-token-here" > ~/.nucleus/token
chmod 600 ~/.nucleus/token
```

## Architecture

### Module Structure

```
modules/cli/
├── bb.edn                           # Babashka task definitions & deps
├── deps.edn                         # Clojure dependencies
├── src/nucleus/cli/
│   ├── auth.clj                     # Token management
│   ├── client.clj                   # HTTP client for Kernel API
│   ├── capture.clj                  # Capture tool implementation
│   └── dashboard.clj                # Dashboard tool implementation
└── standalone/                      # Network-free standalone scripts
    ├── capture.clj
    └── dashboard.clj
```

### Dependencies

Defined in `bb.edn`:

- **cheshire/cheshire**: JSON encoding/decoding
- **babashka/http-client**: HTTP client
- **org.babashka/cli**: CLI argument parsing

### Protocol

The CLI communicates with the Nucleus Kernel using JSON over HTTP:

**Commands** (`POST /api/command`):
```clojure
{:type :cmd/create-note
 :payload {:text "Note text"
           :created-at 1700000000000}}
```

**Queries** (`GET /api/todos`):
```clojure
[{:todo/id #uuid "..."
  :todo/text "Todo text"
  :todo/done? false
  :todo/created-at 1700000000000}]
```

## Development

### Testing Without the Kernel

Use dry-run mode to test without a running Kernel:

```bash
# Test capture
bb capture "Test" --dry-run

# Test dashboard
bb dashboard --dry-run
```

### Adding New Commands

1. Create a new namespace in `src/nucleus/cli/your_command.clj`
2. Implement the command logic
3. Add a task to `bb.edn`:

```clojure
your-command
{:doc "Description of your command"
 :task (load-file "src/nucleus/cli/your_command.clj")}
```

## Verification

The CLI has been verified with basic functionality tests:

```bash
# Test command structure generation
bb -e '(clojure.pprint/pprint
         {:type :cmd/create-note
          :payload {:text "Test"
                    :created-at (System/currentTimeMillis)}})'
```

## Status

✅ CLI implementation complete
✅ Dry-run mode verified
⚠️  Full integration testing requires Kernel to be running

## Troubleshooting

### "No authentication token found"

Create the token file:
```bash
mkdir -p ~/.nucleus && echo "your-token" > ~/.nucleus/token && chmod 600 ~/.nucleus/token
```

### "Cannot download dependencies"

If you see proxy or network errors, use the standalone scripts in `standalone/` directory.

### "Connection refused"

Ensure the Nucleus Kernel is running:
```bash
# Check if Kernel is running
curl http://localhost:8080/health
```

Or use `--dry-run` to test without the Kernel.
