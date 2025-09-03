Observer {
	var k, subj;
	*new { | name, subj, updateFunc |
		^super.new.init(name, subj, updateFunc);
	}
	init{ | name, subj, updateFunc |
		k = Environment.new;
		k.know_(true);
		k.putAll(
			(
				name: name
			)
		);
		subj !? {
			(subj.class == Subject).if{
				this.subj = subj.attach(this);
			};
		};
		updateFunc !? {
			this.update = updateFunc;
		}
	}
	getState {
		^this.subj.state;
	}

	update {
		var st = this.getState.value;
		^k.updateFunc.value(st);
	}

	update_{ | func |
		k.add(\updateFunc->{ | env |
			func;
		});
	}

	doesNotUnderstand { |selector ... args|
		^k.performList(selector, args)
	}
}

ObserverList [slot] : Array {
	*newFrom { | aCollection |
		var newCollection = this.new(aCollection.size);
		aCollection.do {| item | newCollection.add(item)};
		^newCollection;
	}
	add { | observer |
		(observer.class == Observer).if{
			super.add(observer);
		}{
			"not an Observer instance".postln;
		}
	}
}

Subject {
	var <>state;
	var <observers;
	classvar <topics;
	var <>maxSize = 4;
	*new { |maxSize|
		^super.new.init(maxSize);
	}

	*addSubjectTopic { | name, state |
		var subj = super.new.init;
		state !? {
			subj.state.putAll(
				state
			);
		};
		topics.put(name, subj);
		Event.addEventType(('subj_'++name).asSymbol, #{
			~subj.state.putAll(
				~subj.state,
				currentEnvironment.reject{|val, key| [\server, \type].includes(key)}
			);
			~subj.notify;
		}, state++(subj:subj));
	}
	*initClass{
		topics = IdentityDictionary.new;
	}
	init { | num |
		maxSize = num ? maxSize;
		observers = ObserverList.new(this.maxSize);
		state = Event.new.know_(true);
	}
	attach { |observer|
		observers.add(observer);
	}
	detach { |observer|
		this.observers.selectIndices{|item| item.name == observer.name}.reverseDo{|i|
			this.observers.removeAt(i)};
	}
	notify {
		this.observers.do(_.update);
	}
}

/*
Subject.addSubjectTopic(\aSubj, (aParam: true, anotherParam: 2))
(type: \subj_aSubj, aParam: false).play
Subject.topics[\aSubj].state

(a: 1, b:2).reject{|val, key| [\b].includes(key)}