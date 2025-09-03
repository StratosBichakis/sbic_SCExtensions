EaseInSine : Warp {
	map{ arg value;
		^sin( 1.5707963 * value );
	}
}
EaseOutSine : Warp {
	map{ arg value;
		^1 + sin( 1.5707963 * (value-1) );
	}
}
EaseInOutSine : Warp {
	map{ arg value;
		^0.5 * (1 + sin( 3.1415926 * (value - 0.5) ) );
	}
}
EaseInQuad : Warp {
	map{ arg value;
		^value*value;
	}
}
EaseOutQuad : Warp {
	map{ arg value;
		^value * (2-value);
	}
}
EaseInOutQuad : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			if(value<0.5){
				^2*value*value;
			}{
				^value*(4-(2*value))-1;
			}
		}
	}
}
EaseInCubic : Warp {
	map{ arg value;
		^value*value*value;
	}
}
EaseOutCubic : Warp {
	map{ arg value;
		value = value-1;
		^value*value*value+1;
	}
}
EaseInOutCubic : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			if(value<0.5){
				^4*value*value*value;
			}{
				value = value-1;
				^value*(2*(value))*(2*(value))+1;
			}
		}
	}
}
EaseInQuart : Warp {
	map{ arg value;
		value = value*value;
		^value*value;
	}
}
EaseOutQuart : Warp {
	map{ arg value;
		value = value-1;
		value = value*value;
		^value*value-1;
	}
}
EaseInOutQuart : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			if(value<0.5){
				value = value*value;
				^8*value*value;	
			}{
				value = value-1;
				value = value*value;
				^1-(8*value*value);
			}
		}
	}
}
EaseInQuint : Warp {
	map{ arg value;
		var value2 = value*value;
		^value*value2*value2;
	}
}
EaseOutQuint : Warp {
	map{ arg value;
		var value2;
		value = value-1;
		value2 = (value-1)*value;
		^value*value2*value2+1;
	}
}
EaseInOutQuint : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			var value2;
			if(value<0.5){
				value2 = value*value;
				^16*value*value2*value2;	
			}{
				var value2;
				value = value-1;
				value2 = value*value;
				^1+(16*value*value2*value2);
			}
		}
	}
}
EaseInExpo : Warp {
	map{ arg value;
		^(pow( 2, 8 * value ) - 1) / 255;
	}
}
EaseOutExpo : Warp {
	map{ arg value;
		^1 - pow( 2, -8 * value );
	}
}
EaseInOutExpo : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			if(value<0.5){
				^(pow( 2, 16 * value ) - 1) / 510;
			}{
				^1 - (0.5 * pow( 2, -16 * (value - 0.5) ) );
			}
		}
	}
}
EaseInCirc : Warp {
	map{ arg value;
		^1 - sqrt( 1 - value );
	}
}
EaseOutCirc : Warp {
	map{ arg value;
		^sqrt( value );
	}
}
EaseInOutCirc : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			if(value<0.5){
				^(1 - sqrt( 1 - ( 2 * value ) )) * 0.5;
			}{
				^(1 + sqrt( 2 * value - 1 )) * 0.5;
			}
		}
	}
}
EaseInBack : Warp {
	map{ arg value;
		^value * value * (2.70158 * value - 1.70158);
	}
}
EaseOutBack : Warp {
	map{ arg value;
		value = value-1;
		^value * value * (2.70158 * value + 1.70158)+1;
	}
}
EaseInOutBack : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			if(value<0.5){
				^value * value * (7 * value - 2.5) * 2;
			}{
				value = value-1;
				^(value) * value * 2 * (7 * value + 2.5) + 1;
			}
		}
	}
}
EaseInElastic : Warp {
	map{ arg value;
		var value2 = value * value;
    	^value2 * value2 * sin( value * pi * 4.5 );
	}
}
EaseOutElastic : Warp {
	map{ arg value;
		var value2 = (value - 1) * (value - 1);
	    ^1 - (value2 * value2 * cos( value * pi * 4.5 ));
	}
}
EaseInOutElastic : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			var value2;
			if( value < 0.45 ) {
			    value2 = value * value;
			    ^8 * value2 * value2 * sin( value * pi * 9 );
			}{
				if( value < 0.55 ) {
			 	   ^0.5 + (0.75 * sin( value * pi * 4 ));
				}{
			    	value2 = (value - 1) * (value - 1);
			    	^1 - (8 * value2 * value2 * sin( value * pi * 9 ));
				}
			}
		}
	}
}
EaseInBounce : Warp {
	map{ arg value;
		^pow( 2, 6 * (value - 1) ) * abs( sin( value * pi * 3.5 ) );
	}
}
EaseOutBounce : Warp {
	map{ arg value;
		^1 - ( pow( 2, -6 * value ) * abs( cos( value * pi * 3.5 ) ) );
	}
}
EaseInOutBounce : Warp {
	map{ arg value;
		if(value.isKindOf(Collection)){
			^value.collect{ |value|
				this.map(value);
			}
		}{
			if( value < 0.5 ) {
			    ^8 * pow( 2, 8 * (value - 1) ) * abs( sin( value * pi * 7 ) );
			}{
			    ^1 - (8 * pow( 2, -8 * value ) * abs( sin( value * pi * 7 ) ));
			}
		}
	}
}

+ Warp {
	*initExtensions{
		warps = warps.putAll(IdentityDictionary[
			\easeInSine -> EaseInSine,
			\easeOutSine -> EaseOutSine,
			\easeInOutSine -> EaseInOutSine,
			\easeInQuad -> 	EaseInQuad,
			\easeOutQuad -> EaseOutQuad,
			\easeInOutQuad -> EaseInOutQuad,
			\easeInCubic -> EaseInCubic,
			\easeOutCubic -> EaseOutCubic,
			\easeInOutCubic -> EaseInOutCubic,
			\easeInQuart -> EaseInQuart,
			\easeOutQuart -> EaseOutQuart,
			\easeInOutQuart -> EaseInOutQuart,
			\easeInQuint -> EaseInQuint,
			\easeOutQuint -> EaseOutQuint,
			\easeInOutQuint -> EaseInOutQuint,
			\easeInExpo -> EaseInExpo,
			\easeOutExpo -> EaseOutExpo,
			\easeInOutExpo -> EaseInOutExpo,
			\easeInCirc -> EaseInCirc,
			\easeOutCirc -> EaseOutCirc,
			\easeInOutCirc -> EaseInOutCirc,
			\easeInBack -> EaseInBack,
			\easeOutBack -> EaseOutBack,
			\easeInOutBack -> EaseInOutBack,
			\easeInElastic -> EaseInElastic,
			\easeOutElastic -> EaseOutElastic,
			\easeInOutElastic -> EaseInOutElastic,
			\easeInBounce -> EaseInBounce,
			\easeOutBounce -> EaseOutBounce,
			\easeInOutBounce -> EaseInOutBounce
		]);
	}
}