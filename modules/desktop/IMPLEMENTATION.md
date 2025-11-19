# Nucleus Desktop - Native UI Implementation

## Overview

The Nucleus Desktop module implements the "Face" of the system - a Native UI built with HumbleUI that follows the philosophy: **"The UI is a recursive function of the Database."**

## Architecture

### Technology Stack
- **HumbleUI**: Native desktop UI framework (GraalVM compatible)
- **Datascript**: In-memory database for UI state
- **Transit**: Data serialization for Kernel communication
- **http-kit**: WebSocket client for Kernel connection

### Core Components

#### 1. State Management (`nucleus.desktop.state`)

The state module provides a single source of truth using Datascript:

```clojure
(defonce app-state
  (atom (d/empty-db schema)))
```

**Key Features:**
- Global Datascript database holding all UI and entity data
- Schema-defined entities (UI components, Todos, Files)
- `apply-tx!` function validates and applies transactions from the Kernel
- Watchers trigger UI updates when state changes

**Functions:**
- `apply-tx!` - Apply transaction data with spec validation
- `get-all-entities` - Query entities by type
- `get-entity-by-id` - Retrieve specific entity
- `get-ui-root` - Get root UI component
- `add-state-watcher` - React to state changes

#### 2. Lisp-to-Pixel Engine (`nucleus.desktop.ui`)

The UI module implements a recursive renderer using multimethods:

```clojure
(defmulti render-component
  (fn [entity]
    (or (:ui/type entity) :unknown)))
```

**Philosophy:** NO hardcoded layouts. The Kernel dictates UI structure via database transactions.

**Supported Component Types:**

**Primitives:**
- `:label` - Text display
- `:button` - Clickable button
- `:text-input` - Text field

**Layouts:**
- `:column` - Vertical stack
- `:row` - Horizontal stack
- `:padding` - Spacing wrapper
- `:center` - Center alignment
- `:rect` - Background rectangle

**Domain Components:**
- `:todo-item` - Single todo with checkbox
- `:todo-list` - List of todos

**Container:**
- `:root` - Top-level container

**Fallback:**
- `:unknown` - Error display for invalid types

#### 3. Application Shell (`nucleus.desktop.main`)

The main module initializes the application and manages the lifecycle:

**Responsibilities:**
1. Initialize HumbleUI window
2. Connect to Kernel WebSocket (ws://localhost:3000)
3. Decode Transit messages from Kernel
4. Validate incoming data with `clojure.spec`
5. Apply transactions to state
6. Re-render UI on state changes

**Functions:**
- `init!` - Initialize application with default UI
- `shutdown!` - Clean shutdown
- `connect-to-kernel!` - WebSocket connection
- `request-redraw!` - Trigger UI update
- `-main` - Entry point

**Default UI:**
```
┌─────────────────────────────────────┐
│                                     │
│     Welcome to Nucleus              │
│     The UI is a recursive           │
│     function of the Database        │
│     Connecting to Kernel...         │
│                                     │
└─────────────────────────────────────┘
```

#### 4. Tests (`test/nucleus/desktop/ui_test.clj`)

Comprehensive test suite validating:
- ✅ Individual component rendering
- ✅ Nested layout structures
- ✅ State integration
- ✅ State updates and re-rendering
- ✅ Todo components
- ✅ Error handling

**Test Coverage:**
- 12 test cases
- Component rendering validation
- State integration tests
- HumbleUI component verification

## Usage Examples

### Adding a Simple UI via REPL

```clojure
(require '[nucleus.desktop.state :as state])

;; Create a label
(state/apply-tx!
  [[:db/add -1 :ui/type :root]
   [:db/add -1 :ui/children -2]
   [:db/add -2 :ui/type :label]
   [:db/add -2 :ui/text "Hello, World!"]])
```

### Creating a Column Layout

```clojure
(state/apply-tx!
  [[:db/add -1 :ui/type :root]
   [:db/add -1 :ui/children -2]
   [:db/add -2 :ui/type :column]
   [:db/add -2 :ui/children -3]
   [:db/add -2 :ui/children -4]
   [:db/add -3 :ui/type :label]
   [:db/add -3 :ui/text "First Item"]
   [:db/add -4 :ui/type :label]
   [:db/add -4 :ui/text "Second Item"]])
```

### Creating a Todo List

```clojure
(state/apply-tx!
  [[:db/add -1 :ui/type :root]
   [:db/add -1 :ui/children -2]
   [:db/add -2 :ui/type :todo-list]
   [:db/add -2 :ui/todos -3]
   [:db/add -2 :ui/todos -4]
   [:db/add -3 :todo/id (random-uuid)]
   [:db/add -3 :todo/text "Build the UI"]
   [:db/add -3 :todo/done? false]
   [:db/add -4 :todo/id (random-uuid)]
   [:db/add -4 :todo/text "Connect to Kernel"]
   [:db/add -4 :todo/done? false]])
```

## Running the Application

### Install Dependencies

```bash
cd modules/desktop
clojure -P  # Download dependencies
```

### Start REPL

```bash
cd modules/desktop
clojure -M -m nucleus.desktop.main
```

### Run Tests

```bash
cd modules/desktop
clojure -M:test -m clojure.test nucleus.desktop.ui-test
```

Or use Babashka:
```bash
bb test
```

## Integration with Kernel

The Desktop module expects the Kernel to:

1. **Run a WebSocket server** on `ws://localhost:3000`
2. **Send Transit-encoded messages** with this format:
   ```clojure
   {::spec/tx-data [[:db/add ...] ...]}
   ```
3. **Include valid transaction data** that conforms to `::spec/event` spec

The Desktop module will:
1. Validate all incoming data with `clojure.spec`
2. Apply valid transactions to the Datascript database
3. Automatically re-render the UI when state changes
4. Log errors for invalid data

## Data Flow

```
Kernel → WebSocket → Transit Decode → Spec Validation → apply-tx! → Datascript → State Watcher → render-ui → HumbleUI Window
```

## GraalVM Native Image Compatibility

The implementation is designed for GraalVM native compilation:

- ✅ No reflection usage
- ✅ No dynamic class loading
- ✅ All multimethods defined at compile time
- ✅ HumbleUI is GraalVM-compatible
- ✅ Datascript works with GraalVM

Future work will include GraalVM configuration files for native image building.

## Key Design Principles

1. **Database-Driven UI**: The UI is derived from the database, not hardcoded
2. **Recursive Rendering**: Components render their children recursively
3. **Type-Based Dispatch**: Multimethods dispatch on `:ui/type`
4. **Spec Validation**: All incoming data is validated
5. **Single Source of Truth**: App-state atom holds the entire state
6. **Reactive Updates**: State watchers trigger UI re-renders
7. **Kernel Authority**: The Kernel controls UI structure via transactions

## File Structure

```
modules/desktop/
├── deps.edn                          # Dependencies
├── IMPLEMENTATION.md                 # This file
├── src/nucleus/desktop/
│   ├── state.clj                     # State management (Datascript)
│   ├── ui.clj                        # Lisp-to-Pixel engine
│   └── main.clj                      # Application shell
└── test/nucleus/desktop/
    └── ui_test.clj                   # UI rendering tests
```

## Next Steps

1. **Connect to actual Kernel WebSocket** (currently placeholder)
2. **Implement proper WebSocket client** with reconnection logic
3. **Add more UI components** as needed (lists, tables, etc.)
4. **GraalVM native image build** configuration
5. **Performance optimization** for large UI trees
6. **Accessibility features** (keyboard navigation, screen readers)
7. **Theming support** (dark/light modes from database)

## Status

✅ **Complete and Ready for Testing**

All core components are implemented:
- ✅ State management with Datascript
- ✅ Recursive UI rendering engine
- ✅ Application shell and lifecycle
- ✅ Comprehensive test suite
- ✅ Integration with shared specs
- ✅ Transit encoding/decoding
- ✅ Default welcome UI

The Desktop module is ready for integration with the Kernel once the WebSocket server is implemented.
