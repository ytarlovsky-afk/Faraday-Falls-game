(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});
  const MUTE_KEY = 'faraday_falls_web_muted';

  class FaradayAudio {
    constructor() {
      this.ctx = null;
      this.muted = false;
      try {
        this.muted = localStorage.getItem(MUTE_KEY) === '1';
      } catch (_) {
        this.muted = false;
      }
    }

    ensureContext() {
      if (this.muted) return null;
      if (!this.ctx) {
        const Ctx = global.AudioContext || global.webkitAudioContext;
        if (!Ctx) return null;
        this.ctx = new Ctx();
      }
      if (this.ctx.state === 'suspended') {
        this.ctx.resume().catch(() => {});
      }
      return this.ctx;
    }

    isMuted() {
      return Boolean(this.muted);
    }

    toggleMute() {
      this.muted = !this.muted;
      try {
        localStorage.setItem(MUTE_KEY, this.muted ? '1' : '0');
      } catch (_) {}
      if (!this.muted) this.playChime();
      return this.muted;
    }

    playTone(freq, duration = 0.18, type = 'sine', gainPeak = 0.14, delay = 0) {
      const ctx = this.ensureContext();
      if (!ctx) return;
      const now = ctx.currentTime + delay;
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(freq, now);
      gain.gain.setValueAtTime(0.0001, now);
      gain.gain.exponentialRampToValueAtTime(gainPeak, now + 0.015);
      gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(now);
      osc.stop(now + duration + 0.02);
    }

    playChime() {
      this.playTone(659.25, 0.16, 'triangle', 0.12, 0);
      this.playTone(987.77, 0.26, 'sine', 0.11, 0.07);
    }

    playBell(index = 0) {
      const scale = [523.25, 587.33, 659.25, 783.99, 880.0];
      const freq = scale[index % scale.length];
      this.playTone(freq, 0.34, 'sine', 0.15, 0);
      this.playTone(freq * 2, 0.22, 'triangle', 0.06, 0.01);
    }

    playVictory() {
      const notes = [523.25, 659.25, 783.99, 1046.5];
      notes.forEach((n, idx) => {
        this.playTone(n, 0.3, 'triangle', 0.14, idx * 0.09);
      });
    }

    playSteamPuff() {
      const ctx = this.ensureContext();
      if (!ctx) return;
      const duration = 0.28;
      const bufferSize = Math.floor(ctx.sampleRate * duration);
      const buffer = ctx.createBuffer(1, bufferSize, ctx.sampleRate);
      const data = buffer.getChannelData(0);
      for (let i = 0; i < bufferSize; i++) {
        data[i] = (Math.random() * 2 - 1) * (1 - i / bufferSize);
      }
      const noise = ctx.createBufferSource();
      noise.buffer = buffer;
      const filter = ctx.createBiquadFilter();
      filter.type = 'bandpass';
      filter.frequency.value = 1100;
      const gain = ctx.createGain();
      gain.gain.setValueAtTime(0.11, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + duration);
      noise.connect(filter);
      filter.connect(gain);
      gain.connect(ctx.destination);
      noise.start();
    }

    playWaterSplash() {
      const ctx = this.ensureContext();
      if (!ctx) return;
      const duration = 0.65;
      const bufferSize = Math.floor(ctx.sampleRate * duration);
      const buffer = ctx.createBuffer(1, bufferSize, ctx.sampleRate);
      const data = buffer.getChannelData(0);
      for (let i = 0; i < bufferSize; i++) {
        const env = Math.sin((i / bufferSize) * Math.PI);
        data[i] = (Math.random() * 2 - 1) * env;
      }
      const noise = ctx.createBufferSource();
      noise.buffer = buffer;
      const filter = ctx.createBiquadFilter();
      filter.type = 'lowpass';
      filter.frequency.setValueAtTime(650, ctx.currentTime);
      filter.frequency.exponentialRampToValueAtTime(1400, ctx.currentTime + 0.25);
      filter.frequency.exponentialRampToValueAtTime(420, ctx.currentTime + duration);
      const gain = ctx.createGain();
      gain.gain.value = 0.18;
      noise.connect(filter);
      filter.connect(gain);
      gain.connect(ctx.destination);
      noise.start();
    }

    playGearCarouselSpin() {
      const ctx = this.ensureContext();
      if (!ctx) return;
      const now = ctx.currentTime;

      // 1. Initial brass latch CLACK
      this.playTone(210, 0.055, 'square', 0.14, 0);
      this.playTone(460, 0.04, 'triangle', 0.09, 0.015);

      // 2. Smooth mechanical motor WHIRRR
      const motorOsc = ctx.createOscillator();
      const motorFilter = ctx.createBiquadFilter();
      const motorGain = ctx.createGain();
      motorOsc.type = 'sawtooth';
      motorOsc.frequency.setValueAtTime(72, now + 0.03);
      motorOsc.frequency.exponentialRampToValueAtTime(148, now + 0.34);
      motorOsc.frequency.exponentialRampToValueAtTime(118, now + 0.72);
      motorOsc.frequency.exponentialRampToValueAtTime(58, now + 0.96);
      motorFilter.type = 'bandpass';
      motorFilter.frequency.setValueAtTime(360, now + 0.03);
      motorFilter.Q.value = 2.4;
      motorGain.gain.setValueAtTime(0.0001, now + 0.02);
      motorGain.gain.exponentialRampToValueAtTime(0.085, now + 0.14);
      motorGain.gain.setValueAtTime(0.075, now + 0.72);
      motorGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.98);
      motorOsc.connect(motorFilter);
      motorFilter.connect(motorGain);
      motorGain.connect(ctx.destination);
      motorOsc.start(now + 0.02);
      motorOsc.stop(now + 1.0);

      // 3. Rhythmic brass cog ticks (accelerating then slowing into lock)
      const tickOffsets = [0.06, 0.14, 0.21, 0.27, 0.33, 0.39, 0.45, 0.52, 0.60, 0.69, 0.79, 0.90];
      tickOffsets.forEach((off, idx) => {
        const pitch = 520 + (idx % 2) * 140;
        this.playTone(pitch, 0.028, 'triangle', 0.055, off);
      });

      // 4. Final brass detent KA-CHUNK + crisp shop bell chime
      this.playTone(155, 0.085, 'square', 0.13, 0.95);
      this.playTone(880, 0.22, 'sine', 0.09, 0.98);
    }
  }

  FW.soundFx = new FaradayAudio();
})(window);
