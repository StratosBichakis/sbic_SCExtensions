Project {
	var <k;
	*new { | name, directory |
		^super.new.init(name, directory);
	}
	init{ |name, directory|
		k = Environment.new;
		k.know_(true);
		k.putAll(
			(
			name: name,
			dir: directory,
			)
		)
	}

	doesNotUnderstand { |selector ... args|
		^k.performList(selector, args)
	}
}