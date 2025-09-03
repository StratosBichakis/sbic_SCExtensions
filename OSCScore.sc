OSCScore : Score {
	*play { arg list, addr;
		^this.new(list).play(addr);
	}
	*playFromFile { arg path, addr; //not tested
		var list;
		list = thisProcess.interpreter.executeFile(path);
		^this.new(list).play(addr);
	}
	init { arg list;
		score = list;
		super.sort;
	}
	play { arg addr, clock, quant=0.0;
		var size, osccmd, timekeep, inaddr, rout;
		isPlaying.not.if({
			inaddr = addr ? NetAddr("127.0.0.1", 57120);
			size = score.size;
			timekeep = 0;
			routine = Routine({
				size.do { |i|
					var deltatime, msg;
					osccmd = score[i];
					deltatime = osccmd[0];
					msg = osccmd.copyToEnd(1);
					(deltatime-timekeep).wait;
					inaddr.sendBundle(0, *msg);
					timekeep = deltatime;
				};
				isPlaying = false;
			});
			isPlaying = true;
			routine.play(clock, quant);
		}, {"Score already playing".warn;}
		);
	}
	section { arg start = 0, end, configevents;
		var sectionlist;
		if(end.isNil) { end =  this.endTime };
		sectionlist = Array.new;
		score.do { arg item;
			if(item[0].inclusivelyBetween(start, end)) {
			item = item.copy;
			item[0] = item[0] - start;
			sectionlist = sectionlist.add(item);
			}
		};
		sectionlist = sectionlist.add([end - start, [0]]); // add dummy command (cmd_none)
		if(configevents.notNil,
			{if(configevents.isArray,
				{if(configevents[0] == 0.0,
					{sectionlist = sectionlist.addFirst(configevents)},
					{"Configuration events should have a timestamp of 0.0".warn; ^nil})},
				{"Configuration events need to be a bundle array: [time, [events]]".warn;
					^nil})});
		^this.class.new(sectionlist).sort;
	}
}
