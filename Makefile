CLASSPATH = .:lib/AIMA.jar:lib/Desastres.jar

all: compile

compile:
	javac -cp "$(CLASSPATH)" src/classes/*.java

run: compile
	java -cp "$(CLASSPATH)" Main
