JAVAC       := javac
JAVA        := java
SRC_DIR     := src
OUT_DIR     := out
MAIN_CLASS  := finaltask.Main
JAVAC_FLAGS := -encoding UTF-8 -d $(OUT_DIR)

SOURCES := $(shell find $(SRC_DIR) -name "*.java")

.PHONY: all build run rebuild clean help

all: build

build:
	@mkdir -p $(OUT_DIR)
	$(JAVAC) $(JAVAC_FLAGS) $(SOURCES)

run: build
	$(JAVA) -cp $(OUT_DIR) $(MAIN_CLASS)

rebuild: clean build

clean:
	rm -rf $(OUT_DIR)

help:
	@echo "Available targets:"
	@echo "  make build    - Compile all .java files in $(SRC_DIR)/ into $(OUT_DIR)/"
	@echo "  make run      - Build and run $(MAIN_CLASS)"
	@echo "  make rebuild  - Clean $(OUT_DIR)/ and build again"
	@echo "  make clean    - Remove $(OUT_DIR)/ directory"