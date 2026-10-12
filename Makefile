.PHONY: all build run test clean

JAVAC = javac
JAVA = java
SRC = src/model/*.java src/service/*.java src/storage/*.java src/ui/*.java src/util/*.java HotelManagement.java
TEST_SRC = test/HotelManagementTest.java
BIN = bin

all: build

build:
	@mkdir -p $(BIN)
	$(JAVAC) -d $(BIN) $(SRC)
	@echo "Build complete. Classes compiled to $(BIN)/"

run: build
	$(JAVA) -cp $(BIN) HotelManagement

test: build
	$(JAVAC) -d $(BIN) -cp $(BIN) $(TEST_SRC)
	$(JAVA) -ea -cp $(BIN) test.HotelManagementTest

clean:
	rm -rf $(BIN)
	@echo "Cleaned build artifacts."
