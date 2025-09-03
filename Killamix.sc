Killamix {
	classvar <k, <>endless, <>value;
	*initClass{
		k = Environment.new;
		k.know_(true);
	}

	*start{ | isEndless = true |
		var initFunc = {
			var klmx, klmx_gui;
			var defaultStep = 0.25;
			var holdTime = 0.5;
			var klmxKnVals = Array.fill(9, {0})!16;
			var klmxKnStep = Array.fill(9, {defaultStep})!16;
			var klmxKnResetValFunc = Array.fill(9, {{}})!16;
			var klmxKnResetStepFunc = Array.fill(9, {{}})!16;
			var klmxKnDefaultVals = Array.fill(9, {0})!16;
			var lastClick = Array.fill(9, {0})!7;
			var stepSpec = ControlSpec(2e-4, 1e1, \exponential);
			var klmxAbletonDeltaFunc = { | devval |
				if (devval > 64) { devval = 64 - devval };
				devval
			};

			var knobFunc = { |delta, curVal, step|
				var rawStep = klmxAbletonDeltaFunc.(delta);
				var stepVal = rawStep  * step;
				// var newVal = (curVal + stepVal).clip(0.0, 1.0);
				var newVal = curVal + stepVal;
				newVal;
			};

			var allHoldRoutinesArray = Array.fill(7, {|ch| Array.fill(9, { |i|
				Routine.new(
					{
						holdTime.wait;
						klmxKnStep[ch][i] = defaultStep;
				}, 0);
			});
			});


			var klmxInit = {
				MKtl.all[\klmx].free;
				klmx = MKtl(\klmx, "*killamix-mini");
				klmx_gui = MKtlGUI(mktl: klmx);
				this.endless = isEndless;
				klmx.elAt(\kn, \all, \all).do{ | page, ch |
					page.do{ | column, i |
						column.do{ |kn|
							kn.addAction({ | kn |
								if(klmx.elAt(\enc_bt, ch, i).value > 0 ) {
									var val;
									var deltaClick = Main.elapsedTime - lastClick[ch][i];
									lastClick[ch][i] = Main.elapsedTime;
									if(deltaClick < holdTime){
										allHoldRoutinesArray[ch][i].stop;
									};

									val = knobFunc.(
										kn.deviceValue,
										klmxKnStep[ch][i],
										0.01
									).clip(0,1);

									kn.deviceValue = val*127;
									klmxKnStep[ch].put(i, val);
								}{
									var val = knobFunc.(
										kn.deviceValue,
										klmxKnVals[ch][i],
										stepSpec.map(klmxKnStep[ch][i])
									);

									if(endless.not){
										val = val.clip(0, 1);
									};
									//if(type == bi){
									//val = val.unibi}
									klmxKnVals[ch].put(i, val);
									if(endless){
										kn.deviceValue = val.wrap(0, 1)*127;
									}{
										//if(type == bi)
										kn.deviceValue = val*127;
									};
								}
							})
						}
					}
				};

				klmx.elAt(\ch).action_({| elem |
					{ klmx_gui.currentPage_(elem.index); }.defer;
				});

				klmx.elAt(\enc_bt, \all, \all).do { |page, ch|
					page.do{  | column, i|
						column.do{ | bt |
							bt.addAction({ | self |
								if ( self.deviceValue > 0 ) {
									var deltaClick = Main.elapsedTime - lastClick[ch][i];
									lastClick[ch][i] = Main.elapsedTime;
									if(deltaClick < 0.25){ // double click
										klmxKnVals[ch][i] = klmxKnDefaultVals[ch][i];
										klmxKnResetValFunc[ch][i].value;
									};
									allHoldRoutinesArray[ch][i].reset;
									allHoldRoutinesArray[ch][i].play;
									klmx.elAt(\kn, ch, i).deviceValue = klmxKnStep[ch][i]*127;
								} {
									var val = klmxKnVals[ch][i];
									allHoldRoutinesArray[ch][i].stop;
									klmx.elAt(\kn, ch, i).deviceValue = val*127;
									klmxKnResetStepFunc[ch][i].value;
								};
							});


						}
					}
				};

				klmx;
			};

			k.putAll(
				(
					gui: klmx_gui,
					mktl: nil,
					step: klmxKnStep,
					defaultValue: klmxKnDefaultVals,
					onResetVal: klmxKnResetValFunc,
					onResetStep: klmxKnResetStepFunc,
				)
			);
			value = klmxKnVals;
			k.mktl = klmxInit.value;
		};
		initFunc.value;
	}
	// redirect everything to Killamix.k:
	*doesNotUnderstand { |selector ... args|
		^k.performList(selector, args)
	}
}


//doubleClick resets value
/*
Killamix.start

Killamix.vals

(
Killamix.mktl.elAt(\kn, \all, \all).do{ | column, i |
	column.do{ | page, ch |
		page.do{ | kn |
			kn.deviceValue = kn.defaultValue*127;
		}
	}
}
)

TODO:types-> \endless, \bi \uni
create controller class with encoder and button collections
*/
