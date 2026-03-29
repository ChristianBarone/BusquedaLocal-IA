# Compiler and flags
JC      = javac
JFLAGS  = -cp lib/AIMA.jar:lib/Desastres.jar -d out

# Directories
SRC_DIR = src/classes
OUT_DIR = out

# Source files
SOURCES = $(wildcard $(SRC_DIR)/*.java)

# Default target
all: $(OUT_DIR) compile

# Create output directory if it doesn't exist
$(OUT_DIR):
	mkdir -p $(OUT_DIR)

# Compile all Java sources
compile: $(SOURCES)
	$(JC) $(JFLAGS) $(SOURCES)

run-all_exp: all exp1 exp2 exp3 exp4 exp5 exp6 exp7
# Run the main class
run: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.Main

exp1: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.Experiment1_main

exp2: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.Experiment2_main

exp3: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.Experiment3_main

exp4: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.Experiment4_main

exp5: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.Experiment5_main

exp6: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.Experiment6_main

exp7: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.Experiment7_main

demo: all
	java -cp out:lib/AIMA.jar:lib/Desastres.jar classes.DesastresDemo

# Generate Javadoc
doc:
	javadoc -cp lib/AIMA.jar:lib/Desastres.jar -d javadoc $(SOURCES)

# Clean compiled output
clean:
	rm -rf $(OUT_DIR)

.PHONY: all compile run run-all_exp exp1 exp2 exp3 exp4 exp5 exp6 exp7 demo doc clean
