+ SequenceableCollection {
	// fill with interpolation of values between start and end
	*interpolation_floorSize { arg size, start=0.0, end=1.0;
		var obj = this.new(size), step;
		if(size == 1) { ^obj.add(start) };
		step = (end - start) / (size - 1);
		size.floor.do {|i|
			obj.add(start + (i * step));
		};
		^obj
	}

}