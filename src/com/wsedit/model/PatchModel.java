package com.wsedit.model;

/**
 * Lightweight stub model — no business logic, just enough data
 * to populate the GUI prototype with realistic values.
 */
public class PatchModel {

    // ── Identity ─────────────────────────────────────────────────────────────
    public int    bank        = 1;
    public int    number      = 26;
    public String name        = "GussDru";
    public int    structure   = 4;   // 1, 2 or 4 oscillators
    public boolean hardSync   = false;

    // ── Four waves ────────────────────────────────────────────────────────────
    public final WaveModel[] waves = {
        new WaveModel("A", "*GussDru (WSeq #14)", 82,  0, +12, 1.00f),
        new WaveModel("B", "Piano 1",             75,  0,   0, 1.00f),
        new WaveModel("C", "Strings",             68, +7,   0, 1.00f),
        new WaveModel("D", "Choir Aah",           60,  0,  -5, 0.75f),
    };

    // ── Pitch ─────────────────────────────────────────────────────────────────
    public String pitchBendRange = "Global"; // Global | Off | 1-12
    public int    rampAmount     = -24;      // -127..+127
    public int    rampTime       = 18;       //    0..99
    public int    rampVelocity   = 0;        // -127..+127
    public String pitchSrc1      = "LFO 1";
    public int    pitchAmt1      = +42;
    public String pitchSrc2      = "EXVEL";
    public int    pitchAmt2      = 0;

    // ── Filter ────────────────────────────────────────────────────────────────
    public int    filterCutoff   = 74;       //   0..99
    public int    filterExciter  = 32;       //   0..99
    public int    filterKbdTrack = +40;      // -127..+127
    public String filterSrc1     = "ENV 1";
    public int    filterAmt1     = +88;
    public String filterSrc2     = "Velocity";
    public int    filterAmt2     = 0;

    // ── Amp Envelope ─────────────────────────────────────────────────────────
    public final EnvelopeModel ampEnv = new EnvelopeModel(
        8, 52,    // T1, L0
       30, 99,    // T2, L1
       55, 68,    // T3, L2
       40, 99     // T4, L3
    );
    public int    velEnvAmt      = +62;      // -127..+127
    public int    ampKbdTrack    = 0;        // -127..+127

    // ── LFO 1 ────────────────────────────────────────────────────────────────
    public String lfo1Shape      = "Triangle"; // Triangle|Square|Sawtooth|Ramp|Random
    public int    lfo1Rate       = 55;         //   0..99
    public int    lfo1Amt        = 38;         //   0..127
    public int    lfo1Delay      = 12;         //   0..99
    public int    lfo1FadeIn     = 24;         //   0..99
    public boolean lfo1Sync      = false;
    public String lfo1DepthSrc   = "Wheel";
    public int    lfo1DepthAmt   = +64;
    public String lfo1RateSrc    = "Off";
    public int    lfo1RateAmt    = 0;

    // ── LFO 2 ────────────────────────────────────────────────────────────────
    public String lfo2Shape      = "Square";
    public int    lfo2Rate       = 30;
    public int    lfo2Amt        = 20;
    public int    lfo2Delay      = 0;
    public int    lfo2FadeIn     = 0;
    public boolean lfo2Sync      = true;
    public String lfo2DepthSrc   = "Off";
    public int    lfo2DepthAmt   = 0;
    public String lfo2RateSrc    = "Off";
    public int    lfo2RateAmt    = 0;

    // ── Envelope 1 (free modulator) ───────────────────────────────────────────
    public final EnvelopeModel env1 = new EnvelopeModel(
        5,  0,    // T1, L0
       45, 99,    // T2, L1
       60, 70,    // T3, L2
       55, 55     // T4, L3
    );

    // ── Amp Mod ───────────────────────────────────────────────────────────────
    public String ampModSrc1     = "Velocity";
    public int    ampModAmt1     = +55;
    public String ampModSrc2     = "Off";
    public int    ampModAmt2     = 0;

    // ── Bus Assignment (per-wave) ─────────────────────────────────────────────
    public String fxBus          = "BUS-A"; // BUS-A|BUS-B|1/99..|BUS-C|BUS-D|C+D|Patch|All
    public boolean busA          = true;
    public boolean busB          = false;
    public boolean busC          = false;
    public boolean busD          = false;
    public String  abPanSrc      = "Velocity";
    public int     abPanAmt      = +124;

    // ─────────────────────────────────────────────────────────────────────────

    /** Simple 4-segment envelope (Times 1-4, Levels 0-3). */
    public static class EnvelopeModel {
        public int t1, l0, t2, l1, t3, l2, t4, l3;
        public EnvelopeModel(int t1, int l0, int t2, int l1,
                             int t3, int l2, int t4, int l3) {
            this.t1=t1; this.l0=l0;
            this.t2=t2; this.l1=l1;
            this.t3=t3; this.l2=l2;
            this.t4=t4; this.l3=l3;
        }
    }

    /** One oscillator Wave inside a Patch. */
    public static class WaveModel {
        public String id;
        public String pcmName;
        public int    level;
        public int    semi;
        public int    fine;
        public float  tuneSlope;
        public boolean muted = false;

        public WaveModel(String id, String pcmName, int level,
                         int semi, int fine, float tuneSlope) {
            this.id=id; this.pcmName=pcmName; this.level=level;
            this.semi=semi; this.fine=fine; this.tuneSlope=tuneSlope;
        }
    }
}
