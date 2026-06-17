
JAVAC = javac
JAVA  = java -ea
# Logging properties
JAVA := $(JAVA) -Djava.util.logging.config.file=logging.properties

PYTHON = python3


%.class: %.java
	$(JAVAC) $<

loggerTigre.log:
	make run


base-collection: State.class Action.class Observation.class Belief.class

pomdp-collection: POMDP.class Belief2D.class TigreSymPOMDP.class

hsvi-collection: Value.class ValueMap.class HSVI.class


run: base-collection pomdp-collection hsvi-collection Main.class
	$(JAVA) Main

graphics: loggerTigre.log
	$(PYTHON) graphics.py $<

docs:
	mkdir -p ./docs/
	javadoc *.java -d ./docs/
	open ./docs/index.html

clean:
	rm ./*.class

clean-docs:
	rm -rf ./docs/

clean-logs:
	rm ./*.log

clean-full: clean clean-docs clean-logs


.PHONY: run graphics docs clean clean-docs clean-logs clean-full
.PHONY: base-collection pomdp-collection hsvi-collection
