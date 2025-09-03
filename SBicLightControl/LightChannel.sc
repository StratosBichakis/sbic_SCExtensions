LightChannel {
	var <level = 0;
	var stream;
	var refreshTime = 40; //<<-----!!! Need to pass as arguement??
	*new {
		^super.new;
	}

	level_{|val|
		level = val.round(1).clip(0, 0xFF).asInteger
	}

	next {
		var val = stream.next;
		val !? {
			this.level_(val);
		};
		^level;
	}

	fadeTo{|end, time = 0.2, curve = \lin|
		stream = Pseq([this.level, end, curve, 1].asSpec.map(Array.interpolation(time*refreshTime, 0, 1.0))).asStream;
	}
}

LightChannelList [slot] : Array {
	*new { | size |
		var newCollection = super.new(size);
		size.do { newCollection.add(LightChannel()) };
		^newCollection
	}
	*newFrom { | aCollection |
		var newCollection = this.new(aCollection.size);
		aCollection.do {| item | newCollection.add(item)};
		^newCollection
	}

	levels_{|...args|
		args.do { |item, i| this.at(i).level_(item)};
		^this
	}

	levels {
		^this.collect({|item| item.level});
	}

	next {
		^this.collect({|item| item.next});
	}
}

RGBLightNode {
	var <>nodeID, <>addr, <k;
	var <>channels;
	var <numChans = 3;
	var <personalityList;

	*new {|nodeID, addr|
		^super.newCopyArgs(nodeID, addr).init;
	}

	init {
		personalityList = Array.with(\r, \g, \b);
		channels = LightChannelList.new(numChans);

		k = Environment.new;
		k.know_(true);

		k.putAll(
			personalityList.collectAs({|item| (
				item->{ | env, val | channels[personalityList.indexOf(item)].level = val;
			})}, Dictionary)
		);

		^this
	}
}

StrobeLightNode {
	var <>nodeID, <>addr, <k;
	var <>channels;
	var <numChans = 7;
	var <personalityList;

	*new {|nodeID, addr|
		^super.newCopyArgs(nodeID, addr).init;
	}

	init {
		personalityList = Array.with(\hi_light, \lo_light, \duration, \strobe_freq, \rise_time, \fall_time, \seq_trig);
		channels = LightChannelList.new(numChans);

		k = Environment.new;
		k.know_(true);

		k.putAll(
			personalityList.drop(-1).collectAs({|item| (
				item->{ | env, val | channels[personalityList.indexOf(item)].level = val;
			})}, Dictionary)
		);

		^this
	}

	ping { |fireOnce = true|
		var val;
		if(fireOnce) {
			val = channels[personalityList.indexOf(\seq_trig)].level + 1;
			val = max(1, val%256);
		}{
			val = 0;
		};
		channels[personalityList.indexOf(\seq_trig)].level = val;
		^this
	}
	// redirect everything to Killamix.k:
	doesNotUnderstand { |selector ... args|
		^k.performList(selector, args);
	}

/*	hi_light_ { | val |
		channels[personalityList.indexOf(\hi_light)].level = val;
	}

	lo_light_ { | val |
		channels[personalityList.indexOf(\lo_light)].level = val;
	}

	duration_ { | val |
		channels[personalityList.indexOf(\duration)].level = val;
	}

	strobe_freq_ { | val |
		channels[personalityList.indexOf(\strobe_freq)].level = val;
	}

	rise_time_ { | val |
		channels[personalityList.indexOf(\rise_time)].level = val;

	}

	fall_time_{ | val |
		channels[personalityList.indexOf(\fall_time)].level = val;
	}*/
}

LightsNodeList [slot] : Array {
	var data;
	*newFrom { | aCollection |
		var newCollection = this.new(aCollection.size);
		aCollection.do {| item | newCollection.add(item)};
		^newCollection
	}

	data {
		^this.collect({|item, i|
			var filler = if(i < (this.size-1)) {0!(this.at(i+1).addr - item.addr - item.numChans)};
			item.channels.next++filler
		});
	}
}

ArtNetPacket {
	classvar opCodeDmx = 0x5000;
	var <>universe;
	var length;
	var header;
	// var lengthWord = [length>>8, length &0xFF];
	var protoVer = 0x0E;
	var sequence = 0x00;
	var physical = 0x00;
	var sequenceOffset = 12;
	*new{ | universe = 0, length = 512 |
		^super.newCopyArgs(universe, length).init;
	}

	*id {
		^"Art-Net".ascii++0x00;
	}

	init {
		var lsb = { | val |
			val&0xFF
		};

		var msb = { | val |
			val>>8
		};
		var header_ = this.class.id++lsb.(opCodeDmx)++msb.(opCodeDmx)++msb.(protoVer)++lsb.(protoVer)++sequence++physical++msb.(universe)++lsb.(universe)++msb.(length)++lsb.(length);
		header = header_.collectAs({ | item | item }, Int8Array);
		// header.postln;
		^this
	}

	with { |payload|
		sequence = sequence + 1;
		sequence = sequence & 0xFF;
		sequence = max(1, sequence);

		^header.put(sequenceOffset, sequence) ++ payload
	}
}

LightsController {
	var <>addr;
	var <>lights;
	var artNetPacket;
	var <numLights;
	// classvar <doesRefresh = false;

	*new{ | addr, numLights|
		^super.newCopyArgs(addr, numLights).init;
	}

	init{
		addr = this.addr ? NetAddr("2.0.0.2", 6454);
		numLights = this.numLights ? 6;
		// NetAddr.broadcastFlag_(true);
		this.lights = LightsNodeList.newFrom(this.numLights.collect({|i| StrobeLightNode(i, 10*i+1)}));
		artNetPacket = ArtNetPacket.new(length: this.lights.data.flat.size);
	}

	send{
		this.addr.sendRaw(artNetPacket.with(this.data));
	}

	data {
		^lights.data.flat.collectAs({ | item | item }, Int8Array);
	}
}//LightsNet