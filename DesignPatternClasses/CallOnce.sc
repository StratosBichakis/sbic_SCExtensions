CallOnlyOnce {
	*new { | hasCalled, callFunc |
		if(hasCalled.not){
			callFunc.value;
			hasCalled = true;
		};
		^hasCalled;
	}
}