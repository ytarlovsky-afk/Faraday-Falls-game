(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});

  const EXPRESS_REGIONS = [
    { id: 'MEXICO', label: 'México', accent: '#E57373', basePhase: 0.70 },
    { id: 'ITALIA', label: 'Italia', accent: '#66BB6A', basePhase: 0.58 },
    { id: 'IRELAND', label: 'Ireland', accent: '#2E9B5F', basePhase: 0.76 },
    { id: 'CHINA', label: 'China', accent: '#FFB74D', basePhase: 0.64 },
  ];

  const CONSIST_OFFSETS = {
    LOCOMOTIVE: 0.0,
    DISH_CAR_1: 0.122,
    DISH_CAR_2: 0.252,
    RETURN_FLATCAR: 0.382,
    CABOOSE: 0.486,
  };

  // Pixel-verified waypoints traced directly along the painted silver rails in img_room_gravy_train.jpg.
  // Direction matches the painted locomotives on every counter (México/Italia/Ireland clockwise; China counter-clockwise).
  const TRACK_WAYPOINTS = {
    MEXICO: [
      [0.270, 0.464], [0.258, 0.486], [0.247, 0.516], [0.236, 0.552], [0.224, 0.592],
      [0.212, 0.632], [0.202, 0.670], [0.195, 0.705], [0.183, 0.729], [0.159, 0.743],
      [0.128, 0.749], [0.097, 0.746], [0.072, 0.733], [0.064, 0.712], [0.073, 0.688],
      [0.090, 0.664], [0.111, 0.636], [0.133, 0.608], [0.157, 0.576], [0.182, 0.546],
      [0.208, 0.516], [0.236, 0.486], [0.264, 0.464],
    ],
    ITALIA: [
      [0.415, 0.456], [0.425, 0.482], [0.435, 0.514], [0.433, 0.548], [0.428, 0.584],
      [0.423, 0.622], [0.417, 0.660], [0.412, 0.696], [0.404, 0.722], [0.387, 0.741],
      [0.358, 0.750], [0.328, 0.746], [0.303, 0.732], [0.295, 0.710], [0.300, 0.686],
      [0.312, 0.648], [0.324, 0.610], [0.336, 0.572], [0.349, 0.536], [0.368, 0.500],
      [0.391, 0.468], [0.408, 0.454],
    ],
    IRELAND: [
      [0.614, 0.460], [0.632, 0.488], [0.650, 0.518], [0.662, 0.550], [0.674, 0.584],
      [0.688, 0.618], [0.704, 0.654], [0.717, 0.688], [0.718, 0.712], [0.703, 0.733],
      [0.676, 0.746], [0.640, 0.750], [0.604, 0.745], [0.577, 0.732], [0.570, 0.708],
      [0.576, 0.678], [0.579, 0.640], [0.581, 0.598], [0.582, 0.556], [0.585, 0.514],
      [0.590, 0.480], [0.596, 0.456],
    ],
    CHINA: [
      [0.732, 0.466], [0.750, 0.490], [0.768, 0.520], [0.782, 0.556], [0.792, 0.598],
      [0.799, 0.642], [0.804, 0.682], [0.806, 0.712], [0.824, 0.736], [0.850, 0.747],
      [0.880, 0.750], [0.914, 0.746], [0.942, 0.730], [0.948, 0.706], [0.937, 0.678],
      [0.918, 0.648], [0.898, 0.618], [0.876, 0.588], [0.854, 0.558], [0.828, 0.530],
      [0.800, 0.504], [0.770, 0.482], [0.742, 0.464],
    ],
  };

  function catmullRomPt(p0, p1, p2, p3, u) {
    const u2 = u * u;
    const u3 = u2 * u;
    return {
      x: 0.5 * ((2 * p1[0]) + (-p0[0] + p2[0]) * u + (2 * p0[0] - 5 * p1[0] + 4 * p2[0] - p3[0]) * u2 + (-p0[0] + 3 * p1[0] - 3 * p2[0] + p3[0]) * u3),
      y: 0.5 * ((2 * p1[1]) + (-p0[1] + p2[1]) * u + (2 * p0[1] - 5 * p1[1] + 4 * p2[1] - p3[1]) * u2 + (-p0[1] + 3 * p1[1] - 3 * p2[1] + p3[1]) * u3),
    };
  }

  function buildArcLengthLut(pts, subSteps = 14) {
    const dense = [];
    const n = pts.length;
    for (let i = 0; i < n - 1; i++) {
      const p0 = pts[Math.max(0, i - 1)];
      const p1 = pts[i];
      const p2 = pts[i + 1];
      const p3 = pts[Math.min(n - 1, i + 2)];
      for (let s = 0; s < subSteps; s++) {
        dense.push(catmullRomPt(p0, p1, p2, p3, s / subSteps));
      }
    }
    dense.push({ x: pts[n - 1][0], y: pts[n - 1][1] });
    const aspect = 16 / 9;
    const arc = new Float32Array(dense.length);
    let total = 0;
    for (let i = 1; i < dense.length; i++) {
      const dx = (dense[i].x - dense[i - 1].x) * aspect;
      const dy = dense[i].y - dense[i - 1].y;
      total += Math.hypot(dx, dy);
      arc[i] = total;
    }
    const safeTotal = Math.max(1e-5, total);
    for (let i = 0; i < arc.length; i++) arc[i] /= safeTotal;
    return { dense, arc };
  }

  const TRACK_LUTS = {
    MEXICO: buildArcLengthLut(TRACK_WAYPOINTS.MEXICO),
    ITALIA: buildArcLengthLut(TRACK_WAYPOINTS.ITALIA),
    IRELAND: buildArcLengthLut(TRACK_WAYPOINTS.IRELAND),
    CHINA: buildArcLengthLut(TRACK_WAYPOINTS.CHINA),
  };

  function sampleTrackPoint(regionId, rawProgress) {
    const t = ((rawProgress % 1) + 1) % 1;
    const lut = TRACK_LUTS[regionId] || TRACK_LUTS.MEXICO;
    const arc = lut.arc;
    let lo = 0;
    let hi = arc.length - 1;
    while (lo < hi - 1) {
      const mid = (lo + hi) >> 1;
      if (arc[mid] <= t) lo = mid;
      else hi = mid;
    }
    const span = Math.max(1e-6, arc[hi] - arc[lo]);
    const f = Math.max(0, Math.min(1, (t - arc[lo]) / span));
    const a = lut.dense[lo];
    const b = lut.dense[hi];
    return {
      x: a.x + (b.x - a.x) * f,
      y: a.y + (b.y - a.y) * f,
    };
  }

  function sampleTrackPose(regionId, rawProgress, aspect = 16 / 9) {
    const t = ((rawProgress % 1) + 1) % 1;
    const p = sampleTrackPoint(regionId, t);
    const delta = 0.008;
    const ahead = sampleTrackPoint(regionId, Math.min(0.9995, t + delta));
    const behind = sampleTrackPoint(regionId, Math.max(0.0005, t - delta));
    const dx = (ahead.x - behind.x) * aspect;
    const dy = ahead.y - behind.y;
    const angleRad = Math.atan2(dy, dx);
    const depth = Math.max(0, Math.min(1, (p.y - 0.455) / 0.295));
    const scale = 0.46 + depth * 0.68;
    let tunnelAlpha = 1;
    if (t < 0.075) tunnelAlpha = Math.max(0, t / 0.075);
    else if (t > 0.925) tunnelAlpha = Math.max(0, (1 - t) / 0.075);
    return { x: p.x, y: p.y, angleRad, scale, tunnelAlpha };
  }

  function uprightOrientation(angleRad, maxTiltRad = 0.54) {
    const dx = Math.cos(angleRad);
    const dy = Math.sin(angleRad);
    const facing = dx >= 0 ? 1 : -1;
    const rawTilt = Math.atan2(dy, Math.abs(dx));
    const tiltRad = Math.max(-maxTiltRad, Math.min(maxTiltRad, rawTilt));
    return { facing, tiltRad };
  }

  function roundRectPath(ctx, x, y, w, h, r) {
    const rad = Math.max(0, Math.min(r, Math.min(w, h) * 0.5));
    ctx.beginPath();
    ctx.moveTo(x + rad, y);
    ctx.lineTo(x + w - rad, y);
    ctx.quadraticCurveTo(x + w, y, x + w, y + rad);
    ctx.lineTo(x + w, y + h - rad);
    ctx.quadraticCurveTo(x + w, y + h, x + w - rad, y + h);
    ctx.lineTo(x + rad, y + h);
    ctx.quadraticCurveTo(x, y + h, x, y + h - rad);
    ctx.lineTo(x, y + rad);
    ctx.quadraticCurveTo(x, y, x + rad, y);
    ctx.closePath();
  }

  function drawSpokedWheel(ctx, cx, cy, r, strokeScale) {
    ctx.fillStyle = '#1E130E';
    ctx.beginPath();
    ctx.arc(cx, cy, r, 0, Math.PI * 2);
    ctx.fill();

    ctx.strokeStyle = '#E5AE32';
    ctx.lineWidth = Math.max(0.85, 1.45 * strokeScale);
    ctx.beginPath();
    ctx.arc(cx, cy, r * 0.78, 0, Math.PI * 2);
    ctx.stroke();

    const rIn = r * 0.72;
    ctx.strokeStyle = '#9D6B14';
    ctx.lineWidth = Math.max(0.55, 0.85 * strokeScale);
    ctx.beginPath();
    ctx.moveTo(cx - rIn, cy);
    ctx.lineTo(cx + rIn, cy);
    ctx.moveTo(cx, cy - rIn);
    ctx.lineTo(cx, cy + rIn);
    ctx.stroke();

    ctx.fillStyle = '#FFE082';
    ctx.beginPath();
    ctx.arc(cx, cy, r * 0.28, 0, Math.PI * 2);
    ctx.fill();

    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = Math.max(0.65, 0.95 * strokeScale);
    ctx.beginPath();
    ctx.arc(cx, cy, r, 0, Math.PI * 2);
    ctx.stroke();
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
      [[0.006, 0.535], [0.006, 0.08], [0.048, 0.024], [0.098, 0.012], [0.145, 0.068], [0.15, 0.395], [0.065, 0.44], [0.052, 0.535]],
      [[0.186, 0.365], [0.186, 0.115], [0.215, 0.088], [0.25, 0.14], [0.25, 0.365]],
    ],
    groceryWindows: [
      [[0.316, 0.342], [0.335, 0.296], [0.368, 0.28], [0.388, 0.292], [0.388, 0.345], [0.316, 0.352]],
      [[0.882, 0.092], [0.925, 0.018], [0.985, 0.008], [0.994, 0.085], [0.882, 0.105]],
      [[0.912, 0.155], [0.986, 0.135], [0.986, 0.685], [0.912, 0.66]],
    ],
    apothecaryWindows: [
      [[0.726, 0.438], [0.726, 0.205], [0.768, 0.185], [0.835, 0.178], [0.896, 0.19], [0.896, 0.372], [0.822, 0.376], [0.79, 0.438]],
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
    if (alpha <= 0.06) return;
    const avgScale = (p1.scale + p2.scale) * 0.5;
    const liftY = w * 0.0045 * avgScale;
    const x1 = p1.x * w, y1 = p1.y * h - liftY;
    const x2 = p2.x * w, y2 = p2.y * h - liftY;
    if ((x1 - x2) ** 2 + (y1 - y2) ** 2 > w * w * 0.025) return;
    ctx.save();
    ctx.globalAlpha = alpha;
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = Math.max(1.4, 3.0 * avgScale);
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.stroke();

    ctx.strokeStyle = '#E5AE32';
    ctx.lineWidth = Math.max(0.8, 1.35 * avgScale);
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.stroke();
    ctx.restore();
  }

  function drawLocomotive(ctx, w, h, pose, accent, phase) {
    if (pose.tunnelAlpha <= 0.04) return;
    const cx = pose.x * w, cy = pose.y * h;
    const s = pose.scale;
    const len = w * 0.056 * s;
    const ht = w * 0.030 * s;
    const outlineW = Math.max(0.8, 1.2 * s);
    const { facing, tiltRad } = uprightOrientation(pose.angleRad, 0.52);

    // Rail contact shadow
    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    ctx.fillStyle = 'rgba(20, 9, 5, 0.44)';
    ctx.beginPath();
    ctx.ellipse(cx, cy + ht * 0.01, len * 0.56, ht * 0.17, 0, 0, Math.PI * 2);
    ctx.fill();

    // Upright side-profile anchored with wheel bottoms directly on (cx, cy)
    ctx.translate(cx, cy);
    ctx.scale(facing, 1);
    ctx.rotate(tiltRad);

    const left = -len * 0.50;
    const chassisTop = -ht * 0.36;
    const boilerTop = -ht * 0.84;
    const boilerH = ht * 0.50;
    const cabTop = -ht * 1.06;
    const noseX = left + len * 0.90;

    // 1. Dark cast-iron cowcatcher with brass slat
    ctx.fillStyle = '#1E130E';
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW;
    ctx.lineJoin = 'round';
    ctx.beginPath();
    ctx.moveTo(noseX, -ht * 0.32);
    ctx.lineTo(noseX + len * 0.14, -ht * 0.02);
    ctx.lineTo(noseX - len * 0.02, -ht * 0.02);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    ctx.strokeStyle = '#E5AE32';
    ctx.lineWidth = Math.max(0.7, 1.05 * s);
    ctx.beginPath();
    ctx.moveTo(noseX + len * 0.02, -ht * 0.24);
    ctx.lineTo(noseX + len * 0.11, -ht * 0.04);
    ctx.stroke();

    // 2. Undercarriage frame & brass footplate rail
    roundRectPath(ctx, left, chassisTop, len * 0.92, ht * 0.24, ht * 0.08);
    ctx.fillStyle = '#1E130E';
    ctx.fill();
    ctx.strokeStyle = '#E5AE32';
    ctx.lineWidth = Math.max(0.8, 1.25 * s);
    ctx.beginPath();
    ctx.moveTo(left + len * 0.02, chassisTop + ht * 0.03);
    ctx.lineTo(left + len * 0.91, chassisTop + ht * 0.03);
    ctx.stroke();

    // 3. Cylindrical bronze-iron boiler with warm highlights & brass bands
    const boilerLeft = left + len * 0.34;
    const boilerW = len * 0.56;
    const bg = ctx.createLinearGradient(0, boilerTop, 0, boilerTop + boilerH);
    bg.addColorStop(0, '#6B4732');
    bg.addColorStop(0.45, '#3A2419');
    bg.addColorStop(1, '#1E130E');
    roundRectPath(ctx, boilerLeft, boilerTop, boilerW, boilerH, ht * 0.18);
    ctx.fillStyle = bg;
    ctx.fill();

    // Specular sheen along upper boiler barrel
    ctx.strokeStyle = 'rgba(255, 229, 168, 0.35)';
    ctx.lineWidth = Math.max(0.9, 1.7 * s);
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(boilerLeft + boilerW * 0.08, boilerTop + boilerH * 0.20);
    ctx.lineTo(boilerLeft + boilerW * 0.88, boilerTop + boilerH * 0.20);
    ctx.stroke();

    // Three gleaming burnished-brass boiler bands
    for (const bx of [0.22, 0.50, 0.78]) {
      const bandX = boilerLeft + boilerW * bx;
      ctx.strokeStyle = '#E5AE32';
      ctx.lineWidth = Math.max(1.0, 1.9 * s);
      ctx.beginPath();
      ctx.moveTo(bandX, boilerTop + ht * 0.02);
      ctx.lineTo(bandX, boilerTop + boilerH - ht * 0.02);
      ctx.stroke();

      ctx.strokeStyle = 'rgba(255, 224, 130, 0.85)';
      ctx.lineWidth = Math.max(0.6, 0.95 * s);
      ctx.beginPath();
      ctx.moveTo(bandX, boilerTop + ht * 0.05);
      ctx.lineTo(bandX, boilerTop + boilerH * 0.42);
      ctx.stroke();
    }
    // Horizontal brass handrail
    ctx.strokeStyle = 'rgba(255, 224, 130, 0.82)';
    ctx.lineWidth = Math.max(0.6, 0.95 * s);
    ctx.beginPath();
    ctx.moveTo(boilerLeft + boilerW * 0.05, boilerTop + boilerH * 0.42);
    ctx.lineTo(boilerLeft + boilerW * 0.92, boilerTop + boilerH * 0.42);
    ctx.stroke();

    roundRectPath(ctx, boilerLeft, boilerTop, boilerW, boilerH, ht * 0.18);
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW;
    ctx.stroke();

    // 4. Burnished brass steam dome / bell
    const domeX = boilerLeft + boilerW * 0.36;
    const domeY = boilerTop - ht * 0.02;
    const domeG = ctx.createRadialGradient(domeX - ht * 0.04, domeY - ht * 0.06, 0.5, domeX, domeY, ht * 0.20);
    domeG.addColorStop(0, '#FFE082');
    domeG.addColorStop(0.55, '#E5AE32');
    domeG.addColorStop(1, '#9D6B14');
    ctx.fillStyle = domeG;
    ctx.beginPath();
    ctx.arc(domeX, domeY, ht * 0.17, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW * 0.85;
    ctx.stroke();

    // 5. Flared Victorian smokestack with brass crown collar
    const stackX = boilerLeft + boilerW * 0.78;
    const sg = ctx.createLinearGradient(stackX - len * 0.068, 0, stackX + len * 0.068, 0);
    sg.addColorStop(0, '#1E130E');
    sg.addColorStop(0.5, '#6B4732');
    sg.addColorStop(1, '#1E130E');
    ctx.fillStyle = sg;
    ctx.beginPath();
    ctx.moveTo(stackX - len * 0.042, boilerTop + ht * 0.04);
    ctx.lineTo(stackX - len * 0.068, boilerTop - ht * 0.40);
    ctx.lineTo(stackX + len * 0.068, boilerTop - ht * 0.40);
    ctx.lineTo(stackX + len * 0.042, boilerTop + ht * 0.04);
    ctx.closePath();
    ctx.fill();
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW;
    ctx.stroke();

    roundRectPath(ctx, stackX - len * 0.078, boilerTop - ht * 0.46, len * 0.156, ht * 0.11, ht * 0.04);
    ctx.fillStyle = '#E5AE32';
    ctx.fill();
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW * 0.8;
    ctx.stroke();

    // 6. Warm honey-gold engineer's cab matching img_room_gravy_train.jpg
    const cabLeft = left + len * 0.02;
    const cabW = len * 0.36;
    const cabH = ht * 0.72;
    const cg = ctx.createLinearGradient(0, cabTop, 0, cabTop + cabH);
    cg.addColorStop(0, '#F6BE44');
    cg.addColorStop(0.55, '#DE9122');
    cg.addColorStop(1, '#A85E10');
    roundRectPath(ctx, cabLeft, cabTop, cabW, cabH, ht * 0.06);
    ctx.fillStyle = cg;
    ctx.fill();

    // Subtle regional livery stripe along lower cab waist
    ctx.fillStyle = accent;
    ctx.globalAlpha = pose.tunnelAlpha * 0.72;
    ctx.fillRect(cabLeft + cabW * 0.08, cabTop + cabH * 0.72, cabW * 0.84, cabH * 0.14);
    ctx.globalAlpha = pose.tunnelAlpha;

    // Two glowing lantern-lit mullioned windows
    const winY = cabTop + cabH * 0.16;
    const winH = cabH * 0.44;
    const winW = cabW * 0.33;
    const wg = ctx.createLinearGradient(0, winY, 0, winY + winH);
    wg.addColorStop(0, '#FFF8C4');
    wg.addColorStop(1, '#FFB52E');
    for (const wx of [cabLeft + cabW * 0.12, cabLeft + cabW * 0.55]) {
      roundRectPath(ctx, wx, winY, winW, winH, ht * 0.04);
      ctx.fillStyle = wg;
      ctx.fill();
      ctx.strokeStyle = '#1A0D08';
      ctx.lineWidth = outlineW * 0.85;
      ctx.stroke();
    }

    roundRectPath(ctx, cabLeft, cabTop, cabW, cabH, ht * 0.06);
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW;
    ctx.stroke();

    // Curved overhanging bronze cab roof with brass trim
    ctx.beginPath();
    ctx.moveTo(cabLeft - len * 0.045, cabTop + ht * 0.03);
    ctx.quadraticCurveTo(cabLeft + cabW * 0.50, cabTop - ht * 0.15, cabLeft + cabW + len * 0.045, cabTop + ht * 0.03);
    ctx.lineTo(cabLeft + cabW + len * 0.03, cabTop + ht * 0.10);
    ctx.lineTo(cabLeft - len * 0.03, cabTop + ht * 0.10);
    ctx.closePath();
    ctx.fillStyle = '#3A2419';
    ctx.fill();
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW;
    ctx.stroke();
    ctx.strokeStyle = '#FFE082';
    ctx.lineWidth = Math.max(0.7, 1.05 * s);
    ctx.beginPath();
    ctx.moveTo(cabLeft - len * 0.03, cabTop + ht * 0.08);
    ctx.lineTo(cabLeft + cabW + len * 0.03, cabTop + ht * 0.08);
    ctx.stroke();

    // 7. Glowing warm amber lantern headlamp
    const lampX = noseX + len * 0.035;
    const lampY = boilerTop + boilerH * 0.44;
    const hg = ctx.createRadialGradient(lampX, lampY, 0.5, lampX, lampY, ht * 0.62);
    hg.addColorStop(0, 'rgba(255, 253, 231, 0.96)');
    hg.addColorStop(0.45, 'rgba(255, 202, 40, 0.54)');
    hg.addColorStop(0.8, 'rgba(255, 143, 0, 0.16)');
    hg.addColorStop(1, 'rgba(255, 143, 0, 0)');
    ctx.fillStyle = hg;
    ctx.beginPath();
    ctx.arc(lampX, lampY, ht * 0.62, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = '#FFFDE7';
    ctx.beginPath();
    ctx.arc(lampX, lampY, ht * 0.12, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = '#E5AE32';
    ctx.lineWidth = Math.max(0.7, 1.05 * s);
    ctx.stroke();

    // 8. Spoked vintage brass-and-iron wheels touching rail y = 0 + brass connecting rod
    const rearR = ht * 0.21;
    const frontR = ht * 0.16;
    const w1x = left + len * 0.18, w1y = -rearR;
    const w2x = left + len * 0.46, w2y = -rearR;
    const w3x = left + len * 0.76, w3y = -frontR;
    drawSpokedWheel(ctx, w1x, w1y, rearR, s);
    drawSpokedWheel(ctx, w2x, w2y, rearR, s);
    drawSpokedWheel(ctx, w3x, w3y, frontR, s);

    ctx.strokeStyle = '#FFE082';
    ctx.lineWidth = Math.max(0.85, 1.55 * s);
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(w1x, w1y + rearR * 0.22);
    ctx.lineTo(w3x, w3y + frontR * 0.10);
    ctx.stroke();
    ctx.restore();

    // Rising warm creamy-white steam puffs from the exact world-space smokestack crown
    const localSx = (-len * 0.50) + len * 0.34 + len * 0.56 * 0.78;
    const localSy = -ht * 1.28;
    const rx = localSx * Math.cos(tiltRad) - localSy * Math.sin(tiltRad);
    const ry = localSx * Math.sin(tiltRad) + localSy * Math.cos(tiltRad);
    const sx = cx + facing * rx;
    const sy = cy + ry;
    for (let p = 0; p < 4; p++) {
      const pt = (phase * 2.1 + p * 0.25) % 1;
      const driftBack = -facing * pt * len * 0.36;
      const px = sx + driftBack + Math.sin((pt * 2.4 + p) * Math.PI) * w * 0.004 * s;
      const py = sy - pt * h * 0.048 * s;
      const pr = w * (0.0042 + pt * 0.0115) * s;
      const pAlpha = (1 - pt) * 0.60 * pose.tunnelAlpha * Math.max(0.18, Math.sin(pt * Math.PI));
      const g = ctx.createRadialGradient(px, py, 0.5, px, py, pr);
      g.addColorStop(0, `rgba(255, 251, 242, ${pAlpha})`);
      g.addColorStop(0.55, `rgba(243, 226, 200, ${pAlpha * 0.45})`);
      g.addColorStop(1, 'rgba(243, 226, 200, 0)');
      ctx.fillStyle = g;
      ctx.beginPath();
      ctx.arc(px, py, pr, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  function drawDishCar(ctx, w, h, pose, accent, lifted, targetGlow) {
    if (pose.tunnelAlpha <= 0.04) return;
    const cx = pose.x * w, cy = pose.y * h;
    const s = pose.scale;
    const len = w * 0.048 * s;
    const ht = w * 0.022 * s;
    const outlineW = Math.max(0.75, 1.15 * s);
    const { facing, tiltRad } = uprightOrientation(pose.angleRad, 0.48);

    // Rail contact shadow
    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    ctx.fillStyle = 'rgba(20, 9, 5, 0.40)';
    ctx.beginPath();
    ctx.ellipse(cx, cy + ht * 0.01, len * 0.54, ht * 0.18, 0, 0, Math.PI * 2);
    ctx.fill();

    // 1. Crimson & burnished-gold rounded carriage chassis anchored on rail y = 0
    ctx.save();
    ctx.translate(cx, cy);
    ctx.scale(facing, 1);
    ctx.rotate(tiltRad);

    const wheelR = ht * 0.21;
    const left = -len * 0.50;
    const hullTop = -ht * 0.62;
    const hullH = ht * 0.44;
    drawSpokedWheel(ctx, left + len * 0.24, -wheelR, wheelR, s);
    drawSpokedWheel(ctx, left + len * 0.76, -wheelR, wheelR, s);

    const hg = ctx.createLinearGradient(0, hullTop, 0, hullTop + hullH);
    hg.addColorStop(0, '#DF3B26');
    hg.addColorStop(0.55, '#A91F14');
    hg.addColorStop(1, '#6B110B');
    roundRectPath(ctx, left, hullTop, len, hullH, ht * 0.24);
    ctx.fillStyle = hg;
    ctx.fill();

    // Subtle regional trim ribbon near lower belly
    ctx.strokeStyle = accent;
    ctx.globalAlpha = pose.tunnelAlpha * 0.78;
    ctx.lineWidth = Math.max(0.8, 1.35 * s);
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(left + len * 0.12, hullTop + hullH * 0.76);
    ctx.lineTo(left + len * 0.88, hullTop + hullH * 0.76);
    ctx.stroke();
    ctx.globalAlpha = pose.tunnelAlpha;

    // Polished gold top collar molding
    ctx.strokeStyle = '#FFE082';
    ctx.lineWidth = Math.max(1.0, 1.9 * s);
    ctx.beginPath();
    ctx.moveTo(left + len * 0.05, hullTop + ht * 0.04);
    ctx.lineTo(left + len * 0.95, hullTop + ht * 0.04);
    ctx.stroke();

    // Iconic 3 golden brass studs along crimson hull
    ctx.fillStyle = '#FFE082';
    for (const rx of [0.24, 0.50, 0.76]) {
      ctx.beginPath();
      ctx.arc(left + len * rx, hullTop + hullH * 0.44, ht * 0.068, 0, Math.PI * 2);
      ctx.fill();
    }

    roundRectPath(ctx, left, hullTop, len, hullH, ht * 0.24);
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW;
    ctx.stroke();
    ctx.restore();

    // 2. Gilded platter, warmly lit gourmet dish, and glossy clear glass warming cloche
    const platterY = cy - ht * 0.62;
    const domeR = len * 0.39;
    ctx.translate(cx, platterY);
    ctx.rotate(tiltRad * 0.22 * facing);

    // Warm lantern-lit golden aura around cloche
    const haloR = domeR * (targetGlow ? 1.82 : 1.38);
    const aura = ctx.createRadialGradient(0, -domeR * 0.30, 1, 0, -domeR * 0.30, haloR);
    aura.addColorStop(0, targetGlow ? 'rgba(255, 229, 127, 0.62)' : 'rgba(255, 229, 127, 0.38)');
    aura.addColorStop(0.55, targetGlow ? 'rgba(255, 183, 77, 0.26)' : 'rgba(255, 183, 77, 0.14)');
    aura.addColorStop(1, 'rgba(255, 183, 77, 0)');
    ctx.fillStyle = aura;
    ctx.beginPath();
    ctx.arc(0, -domeR * 0.30, haloR, 0, Math.PI * 2);
    ctx.fill();

    // Gilded brass serving platter
    const pg = ctx.createLinearGradient(0, -domeR * 0.18, 0, domeR * 0.22);
    pg.addColorStop(0, '#FFE082');
    pg.addColorStop(0.55, '#E5AE32');
    pg.addColorStop(1, '#9D6B14');
    ctx.fillStyle = pg;
    ctx.beginPath();
    ctx.ellipse(0, domeR * 0.02, domeR * 1.12, domeR * 0.20, 0, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = 'rgba(26, 13, 8, 0.80)';
    ctx.lineWidth = outlineW * 0.8;
    ctx.stroke();

    if (!lifted) {
      // Warmly illuminated gourmet entrée visible inside the clear glass cloche
      const fg = ctx.createLinearGradient(0, -domeR * 0.62, 0, domeR * 0.06);
      fg.addColorStop(0, '#FFB74D');
      fg.addColorStop(0.55, '#D86B1A');
      fg.addColorStop(1, '#8C360B');
      ctx.fillStyle = fg;
      ctx.beginPath();
      ctx.ellipse(0, 0, domeR * 0.62, domeR * 0.56, 0, Math.PI, 0);
      ctx.closePath();
      ctx.fill();

      ctx.fillStyle = 'rgba(255, 243, 196, 0.78)';
      ctx.beginPath();
      ctx.ellipse(-domeR * 0.06, -domeR * 0.34, domeR * 0.21, domeR * 0.09, 0, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = 'rgba(76, 175, 80, 0.85)';
      ctx.beginPath();
      ctx.arc(domeR * 0.14, -domeR * 0.36, domeR * 0.09, 0, Math.PI * 2);
      ctx.fill();

      // Translucent clear domed glass warming cloche
      const dg = ctx.createLinearGradient(0, -domeR * 0.98, 0, domeR * 0.06);
      dg.addColorStop(0, 'rgba(255, 253, 245, 0.38)');
      dg.addColorStop(0.5, 'rgba(255, 231, 163, 0.20)');
      dg.addColorStop(1, 'rgba(255, 213, 107, 0.34)');
      ctx.fillStyle = dg;
      ctx.beginPath();
      ctx.arc(0, 0, domeR, Math.PI, 0);
      ctx.closePath();
      ctx.fill();

      // Crisp glass rim contour
      ctx.strokeStyle = 'rgba(255, 248, 225, 0.86)';
      ctx.lineWidth = Math.max(0.85, 1.35 * s);
      ctx.beginPath();
      ctx.arc(0, 0, domeR, Math.PI * 1.02, -0.02 * Math.PI);
      ctx.stroke();

      // Glossy curved white glass highlight on upper-left
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.90)';
      ctx.lineWidth = Math.max(1.0, 1.85 * s);
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.arc(0, 0, domeR * 0.78, Math.PI * 1.10, Math.PI * 1.38);
      ctx.stroke();

      // Subtle secondary glass glint on upper-right
      ctx.strokeStyle = 'rgba(255, 248, 225, 0.54)';
      ctx.lineWidth = Math.max(0.7, 1.15 * s);
      ctx.beginPath();
      ctx.arc(0, 0, domeR * 0.80, Math.PI * 1.72, Math.PI * 1.88);
      ctx.stroke();

      // Polished brass-silver finial knob on crown
      ctx.fillStyle = '#E5AE32';
      ctx.beginPath();
      ctx.arc(0, -domeR * 1.02, domeR * 0.15, 0, Math.PI * 2);
      ctx.fill();
      ctx.strokeStyle = 'rgba(26, 13, 8, 0.82)';
      ctx.lineWidth = outlineW * 0.7;
      ctx.stroke();

      ctx.fillStyle = 'rgba(255, 255, 255, 0.85)';
      ctx.beginPath();
      ctx.arc(-domeR * 0.04, -domeR * 1.05, domeR * 0.06, 0, Math.PI * 2);
      ctx.fill();
    } else {
      // Cloche lifted — clean cream porcelain plate on the gilded platter
      ctx.fillStyle = 'rgba(255, 251, 240, 0.90)';
      ctx.beginPath();
      ctx.ellipse(0, 0, domeR * 0.76, domeR * 0.13, 0, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
  }

  function drawReturnCar(ctx, w, h, pose, plateLoaded, highlighted) {
    if (pose.tunnelAlpha <= 0.04) return;
    const cx = pose.x * w, cy = pose.y * h;
    const s = pose.scale;
    const len = w * 0.046 * s;
    const ht = w * 0.020 * s;
    const outlineW = Math.max(0.7, 1.1 * s);
    const { facing, tiltRad } = uprightOrientation(pose.angleRad, 0.48);

    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    if (highlighted && !plateLoaded) {
      const g = ctx.createRadialGradient(cx, cy - ht * 0.45, 1, cx, cy - ht * 0.45, len * 0.82);
      g.addColorStop(0, 'rgba(64, 232, 255, 0.46)');
      g.addColorStop(1, 'rgba(64, 232, 255, 0)');
      ctx.fillStyle = g;
      ctx.beginPath();
      ctx.arc(cx, cy - ht * 0.45, len * 0.82, 0, Math.PI * 2);
      ctx.fill();
    }

    ctx.fillStyle = 'rgba(20, 9, 5, 0.36)';
    ctx.beginPath();
    ctx.ellipse(cx, cy + ht * 0.01, len * 0.52, ht * 0.17, 0, 0, Math.PI * 2);
    ctx.fill();

    ctx.save();
    ctx.translate(cx, cy);
    ctx.scale(facing, 1);
    ctx.rotate(tiltRad);

    const wheelR = ht * 0.22;
    const left = -len * 0.50;
    const deckTop = -ht * 0.58;
    const deckH = ht * 0.40;
    drawSpokedWheel(ctx, left + len * 0.23, -wheelR, wheelR, s);
    drawSpokedWheel(ctx, left + len * 0.77, -wheelR, wheelR, s);

    const dg = ctx.createLinearGradient(0, deckTop, 0, deckTop + deckH);
    dg.addColorStop(0, plateLoaded ? '#3E6B52' : highlighted ? '#1E5869' : '#6B3E26');
    dg.addColorStop(1, plateLoaded ? '#214231' : highlighted ? '#113542' : '#3D2012');
    const railColor = plateLoaded ? '#7CF5B5' : highlighted ? '#40E8FF' : '#E5AE32';

    roundRectPath(ctx, left, deckTop, len, deckH, ht * 0.14);
    ctx.fillStyle = dg;
    ctx.fill();
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW;
    ctx.stroke();

    const railTopY = deckTop - ht * 0.26;
    ctx.strokeStyle = railColor;
    ctx.lineCap = 'round';
    ctx.lineWidth = Math.max(0.9, 1.55 * s);
    for (const px of [0.08, 0.92]) {
      const xPos = left + len * px;
      ctx.beginPath();
      ctx.moveTo(xPos, deckTop);
      ctx.lineTo(xPos, railTopY);
      ctx.stroke();
      ctx.fillStyle = '#FFE082';
      ctx.beginPath();
      ctx.arc(xPos, railTopY, ht * 0.06, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.lineWidth = Math.max(0.75, 1.15 * s);
    ctx.beginPath();
    ctx.moveTo(left + len * 0.08, railTopY + ht * 0.06);
    ctx.lineTo(left + len * 0.92, railTopY + ht * 0.06);
    ctx.stroke();
    ctx.restore();

    if (plateLoaded) {
      const pr = len * 0.34;
      const py = cy - ht * 0.72;
      ctx.fillStyle = '#FFFDF8';
      ctx.beginPath();
      ctx.ellipse(cx, py, pr, pr * 0.34, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.strokeStyle = '#E5AE32';
      ctx.lineWidth = Math.max(0.8, 1.25 * s);
      ctx.stroke();
      ctx.strokeStyle = '#B0BEC5';
      ctx.lineWidth = Math.max(0.7, 0.95 * s);
      ctx.beginPath();
      ctx.ellipse(cx, py, pr * 0.58, pr * 0.19, 0, 0, Math.PI * 2);
      ctx.stroke();
    }
    ctx.restore();
  }

  function drawCaboose(ctx, w, h, pose, accent) {
    if (pose.tunnelAlpha <= 0.04) return;
    const cx = pose.x * w, cy = pose.y * h;
    const s = pose.scale;
    const len = w * 0.042 * s;
    const ht = w * 0.025 * s;
    const outlineW = Math.max(0.75, 1.15 * s);
    const { facing, tiltRad } = uprightOrientation(pose.angleRad, 0.48);

    ctx.save();
    ctx.globalAlpha = pose.tunnelAlpha;
    ctx.fillStyle = 'rgba(20, 9, 5, 0.36)';
    ctx.beginPath();
    ctx.ellipse(cx, cy + ht * 0.01, len * 0.50, ht * 0.16, 0, 0, Math.PI * 2);
    ctx.fill();

    ctx.translate(cx, cy);
    ctx.scale(facing, 1);
    ctx.rotate(tiltRad);

    const wheelR = ht * 0.19;
    const left = -len * 0.50;
    const bodyLeft = left + len * 0.08;
    const bodyW = len * 0.84;
    const bodyTop = -ht * 0.90;
    const bodyH = ht * 0.66;

    drawSpokedWheel(ctx, left + len * 0.25, -wheelR, wheelR, s);
    drawSpokedWheel(ctx, left + len * 0.75, -wheelR, wheelR, s);

    roundRectPath(ctx, left, -ht * 0.30, len, ht * 0.16, ht * 0.06);
    ctx.fillStyle = '#1E130E';
    ctx.fill();

    const bg = ctx.createLinearGradient(0, bodyTop, 0, bodyTop + bodyH * 0.65);
    bg.addColorStop(0, '#F6BE44');
    bg.addColorStop(1, '#DE9122');
    roundRectPath(ctx, bodyLeft, bodyTop, bodyW, bodyH, ht * 0.08);
    ctx.fillStyle = bg;
    ctx.fill();

    ctx.fillStyle = '#A91F14';
    ctx.fillRect(bodyLeft, bodyTop + bodyH * 0.60, bodyW, bodyH * 0.40);

    ctx.strokeStyle = '#FFE082';
    ctx.lineWidth = Math.max(0.8, 1.25 * s);
    ctx.beginPath();
    ctx.moveTo(bodyLeft, bodyTop + bodyH * 0.60);
    ctx.lineTo(bodyLeft + bodyW, bodyTop + bodyH * 0.60);
    ctx.stroke();

    ctx.strokeStyle = accent;
    ctx.globalAlpha = pose.tunnelAlpha * 0.75;
    ctx.lineWidth = Math.max(0.75, 1.15 * s);
    ctx.beginPath();
    ctx.moveTo(bodyLeft + bodyW * 0.08, bodyTop + bodyH * 0.86);
    ctx.lineTo(bodyLeft + bodyW * 0.92, bodyTop + bodyH * 0.86);
    ctx.stroke();
    ctx.globalAlpha = pose.tunnelAlpha;

    const winW = bodyW * 0.28;
    const winH = bodyH * 0.36;
    const winY = bodyTop + bodyH * 0.14;
    const wg = ctx.createLinearGradient(0, winY, 0, winY + winH);
    wg.addColorStop(0, '#FFF8C4');
    wg.addColorStop(1, '#FFB52E');
    for (const wx of [bodyLeft + bodyW * 0.14, bodyLeft + bodyW * 0.58]) {
      roundRectPath(ctx, wx, winY, winW, winH, ht * 0.04);
      ctx.fillStyle = wg;
      ctx.fill();
      ctx.strokeStyle = '#1A0D08';
      ctx.lineWidth = outlineW * 0.8;
      ctx.stroke();
    }

    roundRectPath(ctx, bodyLeft, bodyTop, bodyW, bodyH, ht * 0.08);
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW;
    ctx.stroke();

    // Bronze overhanging roof & clerestory cupola
    roundRectPath(ctx, bodyLeft - len * 0.06, bodyTop - ht * 0.10, bodyW + len * 0.12, ht * 0.14, ht * 0.05);
    ctx.fillStyle = '#3A2419';
    ctx.fill();

    roundRectPath(ctx, bodyLeft + bodyW * 0.28, bodyTop - ht * 0.28, bodyW * 0.44, ht * 0.20, ht * 0.04);
    ctx.fillStyle = '#DE9122';
    ctx.fill();
    ctx.strokeStyle = '#1A0D08';
    ctx.lineWidth = outlineW * 0.8;
    ctx.stroke();

    // Ruby tail lantern
    ctx.fillStyle = '#FF5252';
    ctx.beginPath();
    ctx.arc(left + len * 0.04, bodyTop + bodyH * 0.50, ht * 0.085, 0, Math.PI * 2);
    ctx.fill();
    ctx.restore();
  }

  function drawWhistleStopTrains(ctx, w, h, trainPhase, expressState) {
    const aspect = h > 0 ? w / h : 16 / 9;
    const plateArmed = !!(expressState && expressState.isActive && expressState.selectedPlate);

    if (expressState && expressState.isActive) {
      EXPRESS_REGIONS.forEach((reg) => {
        ctx.save();
        ctx.strokeStyle = plateArmed ? 'rgba(64,232,255,0.34)' : `${reg.accent}36`;
        ctx.lineWidth = plateArmed ? 3.0 : 1.8;
        ctx.lineCap = 'round';
        ctx.beginPath();
        const steps = 96;
        for (let step = 0; step <= steps; step++) {
          const t = 0.04 + (step / steps) * 0.92;
          const pt = sampleTrackPoint(reg.id, t);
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
      const flickerP = extras.livingRoomFlickerProgress ?? 0;
      const isFlickering = flickerP > 0.001 && flickerP < 0.999;
      if (!isFlickering || flickerP > 0.65) {
        drawContainedFlames(ctx, w, h, phase, { l: 0.53, t: 0.628, r: 0.626, b: 0.726 });
      }
      if (isFlickering) {
        // Dramatic dim-and-flicker pulse as the house briefly "holds its breath"
        let dimAlpha = 0;
        if (flickerP < 0.22) dimAlpha = (flickerP / 0.22) * 0.58;
        else if (flickerP < 0.38) dimAlpha = 0.22;
        else if (flickerP < 0.62) dimAlpha = 0.52;
        else dimAlpha = Math.max(0, (1 - (flickerP - 0.62) / 0.38) * 0.45);
        ctx.fillStyle = `rgba(8, 12, 20, ${dimAlpha.toFixed(3)})`;
        ctx.fillRect(0, 0, w, h);
      }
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
      drawContainedFlames(ctx, w, h, phase, { l: 0.448, t: 0.354, r: 0.588, b: 0.494 });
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
      const vx = w * 0.483, vy = h * 0.335, vr = w * 0.038;
      const vg = ctx.createRadialGradient(vx, vy, 1, vx, vy, vr);
      vg.addColorStop(0, `rgba(255,213,79,${0.34 + swirl * 0.18})`);
      vg.addColorStop(0.6, 'rgba(255,143,0,0.16)');
      vg.addColorStop(1, 'rgba(255,143,0,0)');
      ctx.fillStyle = vg;
      ctx.beginPath();
      ctx.arc(vx, vy, vr, 0, Math.PI * 2);
      ctx.fill();
      for (let b = 0; b < 6; b++) {
        const t = (phase * 1.4 + b * 0.16) % 1;
        ctx.fillStyle = `rgba(255,248,225,${(1 - t) * 0.8})`;
        ctx.beginPath();
        ctx.arc(vx + Math.sin((t * 3 + b) * Math.PI) * vr * 0.35, vy + vr * 0.6 - t * vr * 1.2, Math.max(1.2, w * 0.002), 0, Math.PI * 2);
        ctx.fill();
      }
      const cx = w * 0.578, cy = h * 0.336, cr = h * 0.034;
      const cg = ctx.createRadialGradient(cx, cy, 1, cx, cy, cr);
      cg.addColorStop(0, `rgba(64,232,255,${0.34 + (1 - swirl) * 0.18})`);
      cg.addColorStop(1, 'rgba(64,232,255,0)');
      ctx.fillStyle = cg;
      ctx.beginPath();
      ctx.arc(cx, cy, cr, 0, Math.PI * 2);
      ctx.fill();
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
