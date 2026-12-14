(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});

  const EXPRESS_REGIONS = [
    { id: 'MEXICO', label: 'México', accent: '#E57373', basePhase: 0.72 },
    { id: 'ITALIA', label: 'Italia', accent: '#66BB6A', basePhase: 0.56 },
    { id: 'IRISH_PUB', label: 'Irish Pub', accent: '#2E9B5F', basePhase: 0.42 },
    { id: 'PARIS', label: 'Paris', accent: '#64B5F6', basePhase: 0.84 },
    { id: 'CHINA', label: 'China', accent: '#FFB74D', basePhase: 0.64 },
  ];

  const CONSIST_OFFSETS = {
    LOCOMOTIVE: 0.0,
    DISH_CAR_1: 0.145,
    DISH_CAR_2: 0.29,
    RETURN_FLATCAR: 0.435,
    CABOOSE: 0.545,
  };

  const TRACK_GEOM = {
    MEXICO: { tunnelIn: [0.255, 0.45], frontLeft: [0.082, 0.702], uApex: [0.14, 0.746], frontRight: [0.2, 0.702], tunnelOut: [0.264, 0.45] },
    ITALIA: { tunnelIn: [0.405, 0.45], frontLeft: [0.308, 0.704], uApex: [0.362, 0.746], frontRight: [0.416, 0.704], tunnelOut: [0.414, 0.45] },
    IRISH_PUB: { tunnelIn: [0.494, 0.468], frontLeft: [0.460, 0.706], uApex: [0.500, 0.750], frontRight: [0.540, 0.706], tunnelOut: [0.506, 0.468] },
    PARIS: { tunnelIn: [0.61, 0.45], frontLeft: [0.584, 0.704], uApex: [0.638, 0.746], frontRight: [0.692, 0.704], tunnelOut: [0.619, 0.45] },
    CHINA: { tunnelIn: [0.738, 0.45], frontLeft: [0.8, 0.702], uApex: [0.86, 0.746], frontRight: [0.918, 0.702], tunnelOut: [0.747, 0.45] },
  };

  function sampleTrackPoint(regionId, rawProgress) {
    const t = ((rawProgress % 1) + 1) % 1;
    const g = TRACK_GEOM[regionId];
    if (t <= 0.41) {
      const u = t / 0.41;
      const bend = Math.sin(u * Math.PI) * 0.008;
      return {
        x: g.tunnelIn[0] + (g.frontLeft[0] - g.tunnelIn[0]) * u - bend,
        y: g.tunnelIn[1] + (g.frontLeft[1] - g.tunnelIn[1]) * u,
      };
    }
    if (t <= 0.59) {
      const u = (t - 0.41) / 0.18;
      const inv = 1 - u;
      const ctrlX = 2 * g.uApex[0] - 0.5 * (g.frontLeft[0] + g.frontRight[0]);
      const ctrlY = 2 * g.uApex[1] - 0.5 * (g.frontLeft[1] + g.frontRight[1]);
      return {
        x: inv * inv * g.frontLeft[0] + 2 * inv * u * ctrlX + u * u * g.frontRight[0],
        y: inv * inv * g.frontLeft[1] + 2 * inv * u * ctrlY + u * u * g.frontRight[1],
      };
    }
    const u = (t - 0.59) / 0.41;
    const bend = Math.sin(u * Math.PI) * 0.008;
    return {
      x: g.frontRight[0] + (g.tunnelOut[0] - g.frontRight[0]) * u + bend,
      y: g.frontRight[1] + (g.tunnelOut[1] - g.frontRight[1]) * u,
    };
  }

  function sampleTrackPose(regionId, rawProgress, aspect = 16 / 9) {
    const t = ((rawProgress % 1) + 1) % 1;
    const p = sampleTrackPoint(regionId, t);
    const ahead = sampleTrackPoint(regionId, t + 0.012);
    const behind = sampleTrackPoint(regionId, t - 0.012);
    const dx = (ahead.x - behind.x) * aspect;
    const dy = ahead.y - behind.y;
    const angleRad = Math.atan2(dy, dx);
    const depth = Math.max(0, Math.min(1, (p.y - 0.455) / 0.295));
    const scale = 0.48 + depth * 0.66;
    let tunnelAlpha = 1;
    if (t < 0.045) tunnelAlpha = Math.max(0, t / 0.045);
    else if (t > 0.955) tunnelAlpha = Math.max(0, (1 - t) / 0.045);
    return { x: p.x, y: p.y, angleRad, scale, tunnelAlpha };
  }

  const MASKS = {
    livingRoomWindows: [
      [[0.025, 0.005], [0.048, 0.005], [0.048, 0.095], [0.025, 0.08]],
      [[0.068, 0.005], [0.152, 0.005], [0.152, 0.175], [0.068, 0.115]],
      [[0.174, 0.015], [0.21, 0.06], [0.238, 0.13], [0.238, 0.235], [0.174, 0.192]],
      [[0.02, 0.138], [0.045, 0.155], [0.045, 0.305], [0.02, 0.295]],
      [[0.068, 0.17], [0.152, 0.228], [0.152, 0.358], [0.068, 0.318]],
      [[0.176, 0.244], [0.238, 0.288], [0.238, 0.4], [0.176, 0.37]],
      [[0.018, 0.372], [0.044, 0.382], [0.044, 0.72], [0.018, 0.728]],
      [[0.07, 0.395], [0.152, 0.422], [0.152, 0.715], [0.07, 0.735]],
      [[0.176, 0.432], [0.238, 0.452], [0.238, 0.695], [0.176, 0.71]],
    ],
    kitchenWindows: [
      [[0.268, 0.002], [0.365, 0.002], [0.365, 0.064], [0.268, 0.022]],
      [[0.395, 0.002], [0.498, 0.002], [0.498, 0.118], [0.395, 0.076]],
      [[0.52, 0.002], [0.596, 0.002], [0.596, 0.16], [0.52, 0.128]],
      [[0.614, 0.002], [0.674, 0.002], [0.674, 0.194], [0.614, 0.168]],
      [[0.708, 0.382], [0.782, 0.376], [0.782, 0.578], [0.708, 0.574]],
      [[0.868, 0.354], [0.922, 0.366], [0.922, 0.605], [0.868, 0.61]],
      [[0.946, 0.368], [0.998, 0.368], [0.998, 0.605], [0.946, 0.605]],
    ],
    risingSpoonWindows: [
      [[0.758, 0.456], [0.758, 0.215], [0.785, 0.165], [0.822, 0.128], [0.862, 0.112], [0.885, 0.116], [0.885, 0.456]],
      [[0.922, 0.16], [0.978, 0.14], [0.978, 0.625], [0.922, 0.605]],
    ],
    groceryWindows: [
      [[0.316, 0.342], [0.335, 0.296], [0.368, 0.28], [0.388, 0.292], [0.388, 0.345], [0.316, 0.352]],
      [[0.882, 0.092], [0.925, 0.018], [0.985, 0.008], [0.994, 0.085], [0.882, 0.105]],
      [[0.912, 0.155], [0.986, 0.135], [0.986, 0.685], [0.912, 0.66]],
    ],
    apothecaryWindows: [
      [[0.724, 0.505], [0.724, 0.245], [0.752, 0.218], [0.806, 0.202], [0.865, 0.185], [0.885, 0.195], [0.885, 0.495]],
    ],
  };

  function clipPolygon(ctx, pts, w, h) {
    ctx.beginPath();
    pts.forEach(([nx, ny], i) => {
      if (i === 0) ctx.moveTo(nx * w, ny * h);
      else ctx.lineTo(nx * w, ny * h);
    });
    ctx.closePath();
    ctx.clip();
  }

  function drawSnowInPolygons(ctx, w, h, phase, polygons, flakesPerPoly = 10) {
    polygons.forEach((poly, pIdx) => {
      let minX = 1, maxX = 0, minY = 1, maxY = 0;
      for (const [x, y] of poly) {
        if (x < minX) minX = x;
        if (x > maxX) maxX = x;
        if (y < minY) minY = y;
        if (y > maxY) maxY = y;
      }
      ctx.save();
      clipPolygon(ctx, poly, w, h);
      for (let i = 0; i < flakesPerPoly; i++) {
        const seed = (pIdx * 31 + i * 17) % 97;
        const t = (phase * (0.7 + (i % 3) * 0.22) + seed / 97) % 1;
        const nx = minX + ((((seed * 0.137 + Math.sin((t * 2 + i) * Math.PI) * 0.04) % 1) + 1) % 1) * (maxX - minX);
        const ny = minY + t * (maxY - minY);
        const r = Math.max(1.2, w * (0.0018 + (i % 3) * 0.0007));
        ctx.fillStyle = `rgba(242, 250, 255, ${0.55 + (i % 3) * 0.14})`;
        ctx.beginPath();
        ctx.arc(nx * w, ny * h, r, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.restore();
    });
  }

  function drawOutdoorSnow(ctx, w, h, phase, count = 42) {
    for (let i = 0; i < count; i++) {
      const t = (phase * (0.55 + (i % 4) * 0.14) + i / count) % 1;
      const x = (((i * 0.271) % 1) + Math.sin((t * 2 + i) * Math.PI) * 0.025) * w;
      const y = t * h;
      const r = Math.max(1.2, w * (0.0018 + (i % 3) * 0.001));
      ctx.fillStyle = `rgba(255, 255, 255, ${0.42 + (i % 3) * 0.16})`;
      ctx.beginPath();
      ctx.arc(x, y, r, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  function drawContainedFlames(ctx, w, h, phase, rectNorm) {
    const rx = rectNorm.l * w;
    const ry = rectNorm.t * h;
    const rw = (rectNorm.r - rectNorm.l) * w;
    const rh = (rectNorm.b - rectNorm.t) * h;
    ctx.save();
    ctx.beginPath();
    ctx.moveTo(rx, ry + rh);
    ctx.lineTo(rx, ry + rh * 0.28);
    ctx.quadraticCurveTo(rx + rw * 0.5, ry - rh * 0.1, rx + rw, ry + rh * 0.28);
    ctx.lineTo(rx + rw, ry + rh);
    ctx.closePath();
    ctx.clip();

    const flicker = 0.5 + 0.5 * Math.sin(phase * 10 * Math.PI);
    const cx = rx + rw * 0.5;
    const cy = ry + rh * 0.72;
    const grad = ctx.createRadialGradient(cx, cy, 1, cx, cy, rw * (0.55 + flicker * 0.12));
    grad.addColorStop(0, `rgba(255, 245, 157, ${0.52 + flicker * 0.22})`);
    grad.addColorStop(0.55, `rgba(255, 112, 67, ${0.32 + flicker * 0.14})`);
    grad.addColorStop(1, 'rgba(255, 112, 67, 0)');
    ctx.fillStyle = grad;
    ctx.fillRect(rx, ry, rw, rh);

    for (let e = 0; e < 5; e++) {
      const et = (phase * 1.7 + e * 0.2) % 1;
      const ex = rx + rw * (0.22 + e * 0.14) + Math.sin((et * 4 + e) * Math.PI) * rw * 0.06;
      const ey = ry + rh - et * rh * 0.9;
      ctx.fillStyle = `rgba(255, 210, 128, ${(1 - et) * 0.85})`;
      ctx.beginPath();
      ctx.arc(ex, ey, Math.max(1.2, w * 0.002), 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
  }

  function drawCoupling(ctx, w, h, p1, p2) {
    const alpha = Math.min(p1.tunnelAlpha, p2.tunnelAlpha);
    if (alpha <= 0.05) return;
    const x1 = p1.x * w, y1 = p1.y * h, x2 = p2.x * w, y2 = p2.y * h;
    if ((x1 - x2) ** 2 + (y1 - y2) ** 2 > w * w * 0.04) return;
    ctx.save();
    ctx.globalAlpha = alpha;
    ctx.strokeStyle = '#d4af37';
    ctx.lineWidth = Math.max(1.5, 2.2 * ((p1.scale + p2.scale) * 0.5));
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.stroke();
    ctx.restore();
  }

  function drawLocomotive(ctx, w, h, pose, accent, phase) {
    if (pose.tunnelAlpha <= 0.04) return;
    const cx = pose.x * w, cy = pose.y * h;
    const len = w * 0.048 * pose.scale;
    const ht = w * 0.024 * pose.scale;
    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    ctx.translate(cx, cy);
    ctx.rotate(pose.angleRad);
    ctx.fillStyle = 'rgba(0,0,0,0.35)';
    ctx.beginPath();
    ctx.ellipse(0, ht * 0.16, len * 0.52, ht * 0.3, 0, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#261a16';
    ctx.fillRect(-len * 0.2, -ht * 0.45, len * 0.64, ht * 0.56);
    ctx.fillStyle = '#ffd54f';
    ctx.fillRect(len * 0.02, -ht * 0.45, Math.max(1.5, len * 0.04), ht * 0.56);
    ctx.beginPath();
    ctx.arc(len * 0.14, -ht * 0.48, ht * 0.18, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#1b120e';
    ctx.fillRect(len * 0.26, -ht * 0.72, len * 0.11, ht * 0.32);
    ctx.fillStyle = '#d4af37';
    ctx.fillRect(len * 0.24, -ht * 0.78, len * 0.15, ht * 0.11);
    ctx.fillStyle = accent;
    ctx.fillRect(-len * 0.48, -ht * 0.66, len * 0.32, ht * 0.78);
    ctx.fillStyle = '#fff176';
    ctx.fillRect(-len * 0.4, -ht * 0.48, len * 0.15, ht * 0.3);
    ctx.fillStyle = '#d4af37';
    ctx.beginPath();
    ctx.moveTo(len * 0.42, -ht * 0.02);
    ctx.lineTo(len * 0.58, ht * 0.28);
    ctx.lineTo(len * 0.42, ht * 0.3);
    ctx.closePath();
    ctx.fill();
    const hg = ctx.createRadialGradient(len * 0.48, -ht * 0.24, 0.5, len * 0.48, -ht * 0.24, ht * 0.52);
    hg.addColorStop(0, 'rgba(255,249,196,0.92)');
    hg.addColorStop(1, 'rgba(255,202,40,0)');
    ctx.fillStyle = hg;
    ctx.beginPath();
    ctx.arc(len * 0.48, -ht * 0.24, ht * 0.52, 0, Math.PI * 2);
    ctx.fill();
    ctx.restore();

    const sx = cx + Math.cos(pose.angleRad) * len * 0.3;
    const sy = cy + Math.sin(pose.angleRad) * len * 0.3 - ht * 0.55;
    for (let p = 0; p < 3; p++) {
      const pt = (phase * 2.2 + p * 0.33) % 1;
      const px = sx + Math.sin((pt * 2.5 + p) * Math.PI) * w * 0.005 * pose.scale;
      const py = sy - pt * h * 0.05 * pose.scale;
      const pr = w * (0.005 + pt * 0.01) * pose.scale;
      const g = ctx.createRadialGradient(px, py, 0.5, px, py, pr);
      g.addColorStop(0, `rgba(255,255,255,${(1 - pt) * 0.48 * pose.tunnelAlpha})`);
      g.addColorStop(1, 'rgba(255,255,255,0)');
      ctx.fillStyle = g;
      ctx.beginPath();
      ctx.arc(px, py, pr, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  function drawDishCar(ctx, w, h, pose, accent, lifted, targetGlow) {
    if (pose.tunnelAlpha <= 0.04) return;
    const cx = pose.x * w, cy = pose.y * h;
    const len = w * 0.042 * pose.scale;
    const ht = w * 0.018 * pose.scale;
    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    ctx.translate(cx, cy);
    ctx.rotate(pose.angleRad);
    ctx.fillStyle = '#4e342e';
    ctx.fillRect(-len * 0.5, -ht * 0.05, len, ht * 0.44);
    ctx.strokeStyle = accent;
    ctx.lineWidth = Math.max(1.2, 2.2 * pose.scale);
    ctx.beginPath();
    ctx.moveTo(-len * 0.42, ht * 0.17);
    ctx.lineTo(len * 0.42, ht * 0.17);
    ctx.stroke();
    ctx.restore();

    const platterY = cy - ht * 0.14;
    const domeR = len * 0.34;
    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    if (!lifted) {
      const haloR = domeR * (targetGlow ? 1.85 : 1.45);
      const hg = ctx.createRadialGradient(cx, platterY - domeR * 0.3, 1, cx, platterY - domeR * 0.3, haloR);
      hg.addColorStop(0, targetGlow ? 'rgba(255,241,118,0.72)' : 'rgba(255,229,127,0.45)');
      hg.addColorStop(1, 'rgba(255,183,77,0)');
      ctx.fillStyle = hg;
      ctx.beginPath();
      ctx.arc(cx, platterY - domeR * 0.3, haloR, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = '#ffe082';
      ctx.beginPath();
      ctx.ellipse(cx, platterY, domeR * 1.1, domeR * 0.25, 0, 0, Math.PI * 2);
      ctx.fill();

      const dg = ctx.createLinearGradient(cx, platterY - domeR, cx, platterY);
      dg.addColorStop(0, '#fff8e1');
      dg.addColorStop(0.55, '#ffca28');
      dg.addColorStop(1, '#d48b1b');
      ctx.fillStyle = dg;
      ctx.beginPath();
      ctx.arc(cx, platterY, domeR, Math.PI, 0);
      ctx.closePath();
      ctx.fill();
    } else {
      ctx.fillStyle = 'rgba(212,175,55,0.75)';
      ctx.beginPath();
      ctx.ellipse(cx, platterY, domeR * 0.9, domeR * 0.2, 0, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
  }

  function drawReturnCar(ctx, w, h, pose, plateLoaded, highlighted) {
    if (pose.tunnelAlpha <= 0.04) return;
    const cx = pose.x * w, cy = pose.y * h;
    const len = w * 0.042 * pose.scale;
    const ht = w * 0.018 * pose.scale;
    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    if (highlighted && !plateLoaded) {
      const g = ctx.createRadialGradient(cx, cy, 1, cx, cy, len * 0.85);
      g.addColorStop(0, 'rgba(64,232,255,0.52)');
      g.addColorStop(1, 'rgba(64,232,255,0)');
      ctx.fillStyle = g;
      ctx.beginPath();
      ctx.arc(cx, cy, len * 0.85, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.translate(cx, cy);
    ctx.rotate(pose.angleRad);
    ctx.fillStyle = plateLoaded ? '#2e5947' : highlighted ? '#1a4b5c' : '#37474f';
    ctx.strokeStyle = plateLoaded ? '#69f0ae' : highlighted ? '#40e8ff' : '#d4af37';
    ctx.lineWidth = Math.max(1.1, 1.6 * pose.scale);
    ctx.fillRect(-len * 0.5, -ht * 0.05, len, ht * 0.42);
    ctx.strokeRect(-len * 0.5, -ht * 0.05, len, ht * 0.42);
    ctx.restore();

    if (plateLoaded) {
      const pr = len * 0.34;
      ctx.save();
      ctx.globalAlpha = pose.tunnelAlpha;
      ctx.fillStyle = '#fafafa';
      ctx.beginPath();
      ctx.ellipse(cx, cy - ht * 0.2, pr, pr * 0.42, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.strokeStyle = '#90a4ae';
      ctx.lineWidth = 1.2;
      ctx.stroke();
      ctx.restore();
    }
  }

  function drawCaboose(ctx, w, h, pose, accent) {
    if (pose.tunnelAlpha <= 0.04) return;
    const cx = pose.x * w, cy = pose.y * h;
    const len = w * 0.036 * pose.scale;
    const ht = w * 0.02 * pose.scale;
    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    ctx.translate(cx, cy);
    ctx.rotate(pose.angleRad);
    ctx.fillStyle = accent;
    ctx.fillRect(-len * 0.42, -ht * 0.36, len * 0.84, ht * 0.66);
    ctx.fillStyle = '#3e2723';
    ctx.fillRect(-len * 0.18, -ht * 0.56, len * 0.36, ht * 0.24);
    ctx.fillStyle = '#fff59d';
    ctx.fillRect(-len * 0.26, -ht * 0.22, len * 0.18, ht * 0.26);
    ctx.fillRect(len * 0.08, -ht * 0.22, len * 0.18, ht * 0.26);
    ctx.restore();
  }

  function drawIrishPubBooth(ctx, w, h) {
    // Cozy dark-oak & emerald central counter island along the center runner
    ctx.save();
    ctx.beginPath();
    ctx.moveTo(w * 0.486, h * 0.472);
    ctx.lineTo(w * 0.514, h * 0.472);
    ctx.lineTo(w * 0.548, h * 0.715);
    ctx.quadraticCurveTo(w * 0.500, h * 0.778, w * 0.452, h * 0.715);
    ctx.closePath();
    const deckGrad = ctx.createLinearGradient(0, h * 0.47, 0, h * 0.78);
    deckGrad.addColorStop(0, 'rgba(30, 56, 38, 0.86)');
    deckGrad.addColorStop(0.65, 'rgba(20, 68, 44, 0.92)');
    deckGrad.addColorStop(1, 'rgba(46, 30, 20, 0.96)');
    ctx.fillStyle = deckGrad;
    ctx.fill();
    ctx.strokeStyle = 'rgba(230, 192, 102, 0.85)';
    ctx.lineWidth = Math.max(1.5, w * 0.0022);
    ctx.stroke();

    // Subtle gleaming twin brass rails on the Irish Pub loop
    ctx.strokeStyle = 'rgba(242, 212, 136, 0.55)';
    ctx.lineWidth = Math.max(1.1, w * 0.0014);
    ctx.beginPath();
    for (let step = 0; step <= 32; step++) {
      const pt = sampleTrackPoint('IRISH_PUB', step / 32);
      if (step === 0) ctx.moveTo(pt.x * w, pt.y * h);
      else ctx.lineTo(pt.x * w, pt.y * h);
    }
    ctx.stroke();

    // Front brass-framed emerald "IRISH PUB" crest plaque at nose of center booth
    const pw = w * 0.088;
    const ph = h * 0.052;
    const px = w * 0.50 - pw / 2;
    const py = h * 0.768;
    ctx.fillStyle = '#144d31';
    ctx.strokeStyle = '#e8c468';
    ctx.lineWidth = Math.max(1.4, w * 0.002);
    ctx.beginPath();
    ctx.roundRect ? ctx.roundRect(px, py, pw, ph, 6) : ctx.rect(px, py, pw, ph);
    ctx.fill();
    ctx.stroke();

    // Tiny golden shamrock emblem + "IRISH PUB" label
    ctx.fillStyle = '#69f0ae';
    const sx = w * 0.50;
    const sy = py + ph * 0.34;
    const sr = Math.max(2, w * 0.0034);
    ctx.beginPath();
    ctx.arc(sx - sr * 0.9, sy, sr, 0, Math.PI * 2);
    ctx.arc(sx + sr * 0.9, sy, sr, 0, Math.PI * 2);
    ctx.arc(sx, sy - sr * 0.9, sr, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = '#fdf5e4';
    ctx.font = `800 ${Math.max(8, Math.round(w * 0.0105))}px Cinzel, Georgia, serif`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText('IRISH PUB', sx, py + ph * 0.74);
    ctx.restore();
  }

  function drawWhistleStopTrains(ctx, w, h, trainPhase, expressState) {
    const aspect = h > 0 ? w / h : 16 / 9;
    const plateArmed = !!(expressState && expressState.isActive && expressState.selectedPlate);

    drawIrishPubBooth(ctx, w, h);

    if (expressState && expressState.isActive) {
      EXPRESS_REGIONS.forEach((reg) => {
        ctx.save();
        ctx.strokeStyle = plateArmed ? 'rgba(64,232,255,0.34)' : `${reg.accent}44`;
        ctx.lineWidth = plateArmed ? 3.2 : 2.1;
        ctx.beginPath();
        for (let step = 0; step <= 32; step++) {
          const pt = sampleTrackPoint(reg.id, step / 32);
          if (step === 0) ctx.moveTo(pt.x * w, pt.y * h);
          else ctx.lineTo(pt.x * w, pt.y * h);
        }
        ctx.stroke();
        ctx.restore();
      });
    }

    ctx.save();
    ctx.beginPath();
    ctx.rect(0, h * 0.42, w, h * 0.4);
    ctx.clip();

    EXPRESS_REGIONS.forEach((reg) => {
      const headT = (reg.basePhase + trainPhase) % 1;
      const locoPose = sampleTrackPose(reg.id, headT - CONSIST_OFFSETS.LOCOMOTIVE, aspect);
      const d1Pose = sampleTrackPose(reg.id, headT - CONSIST_OFFSETS.DISH_CAR_1, aspect);
      const d2Pose = sampleTrackPose(reg.id, headT - CONSIST_OFFSETS.DISH_CAR_2, aspect);
      const retPose = sampleTrackPose(reg.id, headT - CONSIST_OFFSETS.RETURN_FLATCAR, aspect);
      const cabPose = sampleTrackPose(reg.id, headT - CONSIST_OFFSETS.CABOOSE, aspect);

      drawCoupling(ctx, w, h, locoPose, d1Pose);
      drawCoupling(ctx, w, h, d1Pose, d2Pose);
      drawCoupling(ctx, w, h, d2Pose, retPose);
      drawCoupling(ctx, w, h, retPose, cabPose);

      const regionCars = expressState ? expressState.cars.filter((c) => c.region === reg.id) : [];
      const dish1 = regionCars.filter((c) => !c.isOutbound)[0];
      const dish2 = regionCars.filter((c) => !c.isOutbound)[1];
      const retCar = regionCars.find((c) => c.isOutbound);

      const units = [
        { y: cabPose.y, type: 'cab', pose: cabPose },
        { y: retPose.y, type: 'ret', pose: retPose },
        { y: d2Pose.y, type: 'd2', pose: d2Pose },
        { y: d1Pose.y, type: 'd1', pose: d1Pose },
        { y: locoPose.y, type: 'loco', pose: locoPose },
      ].sort((a, b) => a.y - b.y);

      for (const u of units) {
        if (u.type === 'loco') drawLocomotive(ctx, w, h, u.pose, reg.accent, trainPhase * 2);
        else if (u.type === 'd1') {
          const needed = !!(expressState && dish1 && expressState.targetDishes.includes(dish1.dish) && !expressState.collectedDishes.includes(dish1.dish));
          drawDishCar(ctx, w, h, u.pose, reg.accent, !!dish1?.clocheLifted, needed);
        } else if (u.type === 'd2') {
          const needed = !!(expressState && dish2 && expressState.targetDishes.includes(dish2.dish) && !expressState.collectedDishes.includes(dish2.dish));
          drawDishCar(ctx, w, h, u.pose, reg.accent, !!dish2?.clocheLifted, needed);
        } else if (u.type === 'ret') {
          drawReturnCar(ctx, w, h, u.pose, !!retCar?.plateLoaded, plateArmed && !retCar?.plateLoaded);
        } else {
          drawCaboose(ctx, w, h, u.pose, reg.accent);
        }
      }
    });
    ctx.restore();

    ctx.save();
    ctx.beginPath();
    ctx.rect(w * 0.798, h * 0.362, w * 0.06, h * 0.106);
    ctx.clip();
    const fCx = w * 0.828;
    for (let i = 0; i < 8; i++) {
      const dt = (trainPhase * 1.6 + i * 0.125) % 1;
      const dx = fCx + ((i % 5) - 2) * w * 0.005 * (0.4 + dt * 0.8);
      const dy = h * (0.368 + dt * 0.096);
      ctx.fillStyle = `rgba(255,236,179,${0.75 - Math.abs(dt - 0.5)})`;
      ctx.beginPath();
      ctx.arc(dx, dy, Math.max(1.3, w * 0.0025), 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
  }

  function drawSceneEffect(ctx, w, h, effectId, phase, extras = {}) {
    ctx.clearRect(0, 0, w, h);
    if (!effectId || effectId === 'NONE') return;

    if (effectId === 'OUTDOOR_SNOW') {
      drawOutdoorSnow(ctx, w, h, phase, 40);
      return;
    }

    if (effectId === 'WHISTLE_STOP') {
      drawWhistleStopTrains(ctx, w, h, extras.trainPhase ?? phase, extras.expressState);
      if (extras.flyingDish) {
        const { startX, startY, progress } = extras.flyingDish;
        if (progress < 1) {
          const curX = (startX + (0.5 - startX) * progress) * w;
          const curY = (startY + (0.92 - startY) * progress - Math.sin(progress * Math.PI) * 0.15) * h;
          const r = Math.max(6, w * 0.02 * (1 - progress * 0.3));
          const g = ctx.createRadialGradient(curX, curY, 1, curX, curY, r * 1.6);
          g.addColorStop(0, '#fff59d');
          g.addColorStop(0.6, 'rgba(255,183,77,0.65)');
          g.addColorStop(1, 'rgba(255,183,77,0)');
          ctx.fillStyle = g;
          ctx.beginPath();
          ctx.arc(curX, curY, r * 1.6, 0, Math.PI * 2);
          ctx.fill();
        }
      }
      if (extras.steamPuff) {
        const { x, y, progress } = extras.steamPuff;
        if (progress < 1) {
          for (let i = 0; i < 4; i++) {
            const px = x * w + (i - 1.5) * w * 0.015 * (0.4 + progress);
            const py = y * h - progress * h * (0.06 + i * 0.012);
            const pr = w * (0.012 + progress * 0.024);
            const g = ctx.createRadialGradient(px, py, 1, px, py, pr);
            g.addColorStop(0, `rgba(255,255,255,${(1 - progress) * 0.72})`);
            g.addColorStop(1, 'rgba(255,255,255,0)');
            ctx.fillStyle = g;
            ctx.beginPath();
            ctx.arc(px, py, pr, 0, Math.PI * 2);
            ctx.fill();
          }
        }
      }
      return;
    }

    if (effectId === 'LIVING_ROOM') {
      drawSnowInPolygons(ctx, w, h, phase, MASKS.livingRoomWindows, 5);
      drawContainedFlames(ctx, w, h, phase, { l: 0.53, t: 0.628, r: 0.626, b: 0.726 });
      return;
    }

    if (effectId === 'KITCHEN') {
      drawSnowInPolygons(ctx, w, h, phase, MASKS.kitchenWindows, 5);
      const pulse = 0.5 + 0.5 * Math.sin(phase * 2 * Math.PI);
      const dx = w * 0.394, dy = h * 0.793, dr = w * (0.024 + pulse * 0.008);
      const g = ctx.createRadialGradient(dx, dy, 1, dx, dy, dr);
      g.addColorStop(0, `rgba(66,232,255,${0.36 + pulse * 0.25})`);
      g.addColorStop(1, 'rgba(0,176,255,0)');
      ctx.fillStyle = g;
      ctx.beginPath();
      ctx.arc(dx, dy, dr, 0, Math.PI * 2);
      ctx.fill();
      return;
    }

    if (effectId === 'RISING_SPOON') {
      drawSnowInPolygons(ctx, w, h, phase, MASKS.risingSpoonWindows, 12);
      drawContainedFlames(ctx, w, h, phase, { l: 0.548, t: 0.406, r: 0.623, b: 0.452 });
      return;
    }

    if (effectId === 'GENERAL_GROCERY') {
      drawSnowInPolygons(ctx, w, h, phase, MASKS.groceryWindows, 9);
      const spinProg = extras.grocerySpinProgress ?? 0;
      const isSpinning = spinProg > 0.001 && spinProg < 0.999;
      // Smooth mechanical ease-in-out curve during spin so overhead & register gears whirl realistically
      const easedSpin = isSpinning
        ? spinProg < 0.5
          ? 2 * spinProg * spinProg
          : 1 - Math.pow(-2 * spinProg + 2, 2) / 2
        : 0;
      const deg = isSpinning ? easedSpin * 720 : phase * 26;
      const gears = [
        [0.468, 0.160, 0.030, 1, 10],   // Left overhead brass gear
        [0.550, 0.125, 0.041, -1, 14],  // Center main overhead brass gear
        [0.668, 0.112, 0.040, 1, 12],   // Right overhead spoked brass gear
        [0.414, 0.392, 0.034, -1, 12],  // Left pillar vertical gear
        [0.804, 0.724, 0.023, 1, 10],   // Cash register Aisle Control gear
      ];
      gears.forEach(([nx, ny, nr, dir, teeth]) => {
        ctx.save();
        ctx.translate(nx * w, ny * h);
        ctx.rotate(((deg * dir) * Math.PI) / 180);
        const r = nr * w;
        const glowAlpha = isSpinning ? 0.92 : 0.34;
        ctx.strokeStyle = isSpinning ? `rgba(255,228,136,${glowAlpha})` : `rgba(245,208,116,${glowAlpha})`;
        ctx.lineWidth = Math.max(1.8, r * 0.11);
        ctx.beginPath();
        ctx.arc(0, 0, r * 0.74, 0, Math.PI * 2);
        ctx.stroke();

        // Inner spokes so rotation is unmistakable
        ctx.lineWidth = Math.max(1.3, r * 0.08);
        for (let s = 0; s < 4; s++) {
          const sa = (s * Math.PI) / 2;
          ctx.beginPath();
          ctx.moveTo(Math.cos(sa) * r * 0.22, Math.sin(sa) * r * 0.22);
          ctx.lineTo(Math.cos(sa) * r * 0.72, Math.sin(sa) * r * 0.72);
          ctx.stroke();
        }

        // Brass gear teeth
        ctx.lineWidth = Math.max(1.8, r * 0.12);
        for (let i = 0; i < teeth; i++) {
          const a = (i * Math.PI * 2) / teeth;
          ctx.beginPath();
          ctx.moveTo(Math.cos(a) * r * 0.75, Math.sin(a) * r * 0.75);
          ctx.lineTo(Math.cos(a) * r * 1.04, Math.sin(a) * r * 1.04);
          ctx.stroke();
        }

        // Center brass rivet
        ctx.fillStyle = isSpinning ? 'rgba(255,244,196,0.92)' : 'rgba(242,208,120,0.45)';
        ctx.beginPath();
        ctx.arc(0, 0, r * 0.2, 0, Math.PI * 2);
        ctx.fill();
        ctx.restore();
      });

      // Animate the pressure gauge dial needle on the Aisle Control cash register
      const gx = 0.818 * w;
      const gy = 0.648 * h;
      const gr = 0.017 * w;
      const needleAngle = -2.1 + (isSpinning ? Math.sin(spinProg * Math.PI) * 2.6 : Math.sin(phase * Math.PI * 2) * 0.12);
      ctx.save();
      ctx.translate(gx, gy);
      ctx.strokeStyle = isSpinning ? '#ff5238' : 'rgba(220,64,44,0.85)';
      ctx.lineWidth = Math.max(1.6, w * 0.0018);
      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.lineTo(Math.cos(needleAngle) * gr, Math.sin(needleAngle) * gr);
      ctx.stroke();
      ctx.fillStyle = '#3b2412';
      ctx.beginPath();
      ctx.arc(0, 0, Math.max(2, gr * 0.18), 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
      return;
    }

    if (effectId === 'APOTHECARY') {
      drawSnowInPolygons(ctx, w, h, phase, MASKS.apothecaryWindows, 14);
      const swirl = 0.5 + 0.5 * Math.sin(phase * 2 * Math.PI);
      const vx = w * 0.48, vy = h * 0.395, vr = w * 0.04;
      const vg = ctx.createRadialGradient(vx, vy, 1, vx, vy, vr);
      vg.addColorStop(0, `rgba(224,64,251,${0.32 + swirl * 0.18})`);
      vg.addColorStop(1, 'rgba(124,77,255,0)');
      ctx.fillStyle = vg;
      ctx.beginPath();
      ctx.arc(vx, vy, vr, 0, Math.PI * 2);
      ctx.fill();
      for (let b = 0; b < 6; b++) {
        const t = (phase * 1.4 + b * 0.16) % 1;
        ctx.fillStyle = `rgba(243,229,245,${(1 - t) * 0.8})`;
        ctx.beginPath();
        ctx.arc(vx + Math.sin((t * 3 + b) * Math.PI) * vr * 0.35, vy + vr * 0.6 - t * vr * 1.2, Math.max(1.2, w * 0.002), 0, Math.PI * 2);
        ctx.fill();
      }
      return;
    }

    if (effectId === 'ROCK_LAB') {
      const pulse = 0.5 + 0.5 * Math.sin(phase * 2 * Math.PI);
      const pts = [[0.345, 0.14], [0.302, 0.258], [0.26, 0.372], [0.232, 0.448], [0.208, 0.508]];
      pts.forEach(([nx, ny], idx) => {
        const wave = 0.5 + 0.5 * Math.sin(phase * 2 * Math.PI - idx * 0.9);
        const r = w * (0.022 + wave * 0.018);
        const g = ctx.createRadialGradient(nx * w, ny * h, 1, nx * w, ny * h, r);
        g.addColorStop(0, `rgba(178,245,255,${0.48 * wave})`);
        g.addColorStop(0.5, `rgba(0,184,212,${0.22 * pulse})`);
        g.addColorStop(1, 'rgba(0,184,212,0)');
        ctx.fillStyle = g;
        ctx.beginPath();
        ctx.arc(nx * w, ny * h, r, 0, Math.PI * 2);
        ctx.fill();
      });
      return;
    }

    if (effectId === 'LITTLE_SPROUTS') {
      const cx = w * 0.593, cy = h * 0.608;
      for (let ring = 0; ring < 3; ring++) {
        const t = (phase + ring * 0.33) % 1;
        ctx.strokeStyle = `rgba(179,229,252,${(1 - t) * 0.62})`;
        ctx.lineWidth = 1.6;
        ctx.beginPath();
        ctx.ellipse(cx, cy, w * (0.012 + t * 0.028), h * (0.008 + t * 0.02), 0, 0, Math.PI * 2);
        ctx.stroke();
      }
      const lights = [[0.28, 0.14], [0.35, 0.18], [0.42, 0.15], [0.49, 0.19], [0.55, 0.14], [0.62, 0.18], [0.68, 0.13]];
      lights.forEach(([nx, ny], idx) => {
        const tw = 0.3 + 0.7 * (0.5 + 0.5 * Math.sin((phase * 2 + idx * 0.31) * Math.PI));
        const r = w * (0.006 + tw * 0.007);
        const g = ctx.createRadialGradient(nx * w, ny * h, 0.5, nx * w, ny * h, r);
        g.addColorStop(0, `rgba(255,245,157,${0.78 * tw})`);
        g.addColorStop(1, 'rgba(255,183,77,0)');
        ctx.fillStyle = g;
        ctx.beginPath();
        ctx.arc(nx * w, ny * h, r, 0, Math.PI * 2);
        ctx.fill();
      });
      return;
    }

    if (effectId === 'MUDROOM') {
      const pulse = 0.5 + 0.5 * Math.sin(phase * 2 * Math.PI);
      const gx = w * 0.505, gy = h * 0.887;
      const gg = ctx.createRadialGradient(gx, gy, 1, gx, gy, w * 0.045);
      gg.addColorStop(0, `rgba(255,213,106,${0.35 + pulse * 0.22})`);
      gg.addColorStop(1, 'rgba(66,232,255,0)');
      ctx.fillStyle = gg;
      ctx.beginPath();
      ctx.ellipse(gx, gy, w * 0.044, h * 0.028, 0, 0, Math.PI * 2);
      ctx.fill();

      const fp = extras.mudroomFloodProgress ?? 0;
      if (fp > 0.001 && fp < 0.999) {
        const level = fp < 0.32 ? fp / 0.32 : fp < 0.68 ? 1 : Math.max(0, 1 - (fp - 0.68) / 0.32);
        ctx.save();
        clipPolygon(ctx, [[0.242, 0.798], [0.835, 0.798], [0.935, 1], [0.115, 1]], w, h);
        const topY = h * (0.985 - level * 0.175);
        const wg = ctx.createLinearGradient(0, topY, 0, h);
        wg.addColorStop(0, `rgba(77,208,225,${0.62 * level})`);
        wg.addColorStop(1, `rgba(0,151,167,${0.75 * level})`);
        ctx.fillStyle = wg;
        ctx.fillRect(0, topY, w, h - topY);
        ctx.restore();
      }
      return;
    }

    if (effectId === 'BATHROOM') {
      const pulse = 0.5 + 0.5 * Math.sin(phase * 2 * Math.PI);
      const ag = ctx.createRadialGradient(w * (0.49 + Math.sin(phase * 2 * Math.PI) * 0.06), h * 0.1, 1, w * 0.5, h * 0.1, w * 0.28);
      ag.addColorStop(0, `rgba(64,232,255,${0.2 + pulse * 0.14})`);
      ag.addColorStop(0.55, `rgba(179,136,255,${0.14})`);
      ag.addColorStop(1, 'rgba(179,136,255,0)');
      ctx.fillStyle = ag;
      ctx.fillRect(w * 0.22, 0, w * 0.56, h * 0.24);

      if (extras.bubblesActive) {
        for (let i = 0; i < 24; i++) {
          const t = (phase * (0.7 + (i % 4) * 0.18) + i * 0.09) % 1;
          const bx = w * (0.12 + ((i * 0.17) % 0.78)) + Math.sin((t * 3 + i) * Math.PI) * w * 0.02;
          const by = h * (0.96 - t * 0.88);
          const br = Math.max(4, w * (0.008 + (i % 4) * 0.004));
          ctx.strokeStyle = i % 2 === 0 ? 'rgba(128,222,234,0.8)' : 'rgba(225,190,231,0.82)';
          ctx.fillStyle = 'rgba(255,255,255,0.16)';
          ctx.lineWidth = 1.4;
          ctx.beginPath();
          ctx.arc(bx, by, br, 0, Math.PI * 2);
          ctx.fill();
          ctx.stroke();
        }
      }
    }
  }

  FW.effects = {
    EXPRESS_REGIONS,
    CONSIST_OFFSETS,
    sampleTrackPoint,
    sampleTrackPose,
    drawSceneEffect,
  };
})(window);
