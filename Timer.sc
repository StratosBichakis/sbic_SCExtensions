TimerCounter {
	var cnt;
	*new {
		^super.new.timerCounterInit;
	}

	timerCounterInit {
		^this.reset;
	}

	reset {
		cnt = Main.elapsedTime;
	}

	elapsedTime {
		^Main.elapsedTime-cnt
	}
}

TimeOut : TimerCounter {
	classvar <jobs;
	var  tclock, <>deadline = 5, func, <>tick = 0.1, killSwitch = true;

	*new { | deadline, callFunc, clock, tick, sched = false |
		^super.new.init(deadline, callFunc, clock, tick, sched);
	}

	*initClass{
		jobs = IdentityDictionary.new;
	}

	*addTimeOutJob { |name, deadline, callFunc, clock, tick, sched = false|
		var job = super.new.init(deadline, callFunc, clock, tick, sched);
		jobs.put(name, job);
		Event.addEventType(('job_'++name).asSymbol, #{
			if(~jobcmd == \procrastinate){
				~job.reset;
			}{
				([\quit, \reschedule].includes(~jobcmd)).if{~job.perform(~jobcmd)}{"not in the job description!".postln;};
			};
		}, (job: job, jobcmd: \procrastinate));
		^job;
/*		Event.addEventType(('job_'++name++'_quit').asSymbol, #{
			~job.quit;
		}, (job: job));
		Event.addEventType(('job_'++name++'_reschedule').asSymbol, #{
			~job.reschedule;
		}, (job: job));*/
	}

	init{ | deadline, callFunc, clock, tick, sched |
		deadline !? {
			this.deadline = deadline;
		};
		callFunc !? {
			func = callFunc;
		};
		tick !? {
			this.tick = tick;
		};
		clock = clock ? TempoClock.new;
		tclock = clock;
		sched.if{this.reschedule};
	}

	reschedule { |clock|
		this.reset;
		killSwitch = false;
		clock = clock ? tclock;
		clock.sched(0.0, {this.value.if{killSwitch = true;func.value;nil;}{this.tick}});
	}

	quit {
		killSwitch = true;
		tclock.clear;
	}

	value {
		killSwitch.if{
			false;
		}{
			^deadline < this.elapsedTime;
		}
	}
	isRunning{
		^killSwitch.not;
	}
}
/*
t = TimeOut.new(3, {Post<<"."});
t.quit
t.reschedule

t.reset
t.deadline
t.value;

t = TempoClock.new.sched(0, {Post<<"_";0.2})
y = TempoClock.new.sched(0, {Post<<".";0.2})
t.clear
*/

/*
d = TimeOut.new(deadline: 2, callFunc:{Post<<"."})
d.reschedule
d.reset

TimeOut.addTimeOutJob(\aJob, 5, {Post<<"."}, tick:1).quit;
(type: \job_aJob, jobcmd: \procrastinate).play
(type: \job_aJob, jobcmd: \quit).play
(type: \job_aJob, jobcmd: \reschedule).play
*/
