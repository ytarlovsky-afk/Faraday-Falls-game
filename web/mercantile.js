(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});

  // Exact normalized positions of the 6 brass buttons on the sloped "Aisle Control" cash register
  const REGISTER_BUTTONS = [
    { id: 'CEREAL', label: 'Cereal', left: 74.9, top: 61.9, width: 7.8, height: 2.7 },
    { id: 'DRY_GOODS', label: 'Dry Goods', left: 74.2, top: 64.8, width: 8.1, height: 2.7 },
    { id: 'BAKING', label: 'Baking', left: 73.5, top: 67.7, width: 8.0, height: 2.7 },
    { id: 'CANNED', label: 'Canned', left: 72.7, top: 70.6, width: 8.1, height: 2.7 },
    { id: 'SNACKS', label: 'Snacks', left: 71.9, top: 73.6, width: 8.2, height: 2.7 },
    { id: 'HOUSEHOLD', label: 'Household', left: 71.1, top: 76.6, width: 8.5, height: 2.9 },
  ];

  // Rich interactive props positioned within the archway shelf box (0..100% of .merc-archway-box)
  const SHELF_PROPS = {
    CEREAL: [
      {
        id: 'merc_prop_cornflakes',
        label: 'Starry Cornflakes',
        left: 24, top: 24, width: 22, height: 20,
        title: 'Starry Cornflakes Box',
        story: 'Crisp golden flakes toasted with alpine clover honey—Mabel swears they stay crunchy even in a blizzard!',
      },
      {
        id: 'merc_prop_boxtop',
        label: 'Golden Box-Top',
        left: 73, top: 47, width: 22, height: 19,
        itemId: 'MERC_BOXTOP_TOKEN',
        title: 'Found: Golden Cereal Box-Top!',
        story: "Tucked behind a crimson tin of rolled oats glints a 1954 Starry Cornflakes brass prize token with Mabel's Rotating Aisle Ledger etched on the back!",
      },
      {
        id: 'merc_prop_oats',
        label: 'Oat Canisters',
        left: 49, top: 72, width: 24, height: 20,
        title: "Mabel's Vintage Oat Canisters",
        story: 'Tall cream-and-brass cylindrical tins packed with steel-cut mountain oats for cozy snowy breakfasts.',
      },
    ],
    DRY_GOODS: [
      {
        id: 'merc_prop_pasta',
        label: 'Pasta Apothecary Jar',
        left: 24, top: 24, width: 23, height: 20,
        title: 'Glass Jar of Golden Fusilli',
        story: 'Ribbon-twirled golden pasta stacked neatly behind hand-blown glass—ready for a bubbling winter bake.',
      },
      {
        id: 'merc_prop_pantry_tag',
        label: 'Copper Gear Tag',
        left: 52, top: 47, width: 22, height: 19,
        itemId: 'MERC_PANTRY_TAG',
        title: "Found: Jasper's Pantry Gear Tag!",
        story: "Wedged neatly beneath a jar of red lentils is Jasper's stamped copper calibration tag explaining how the 6-sector rotating drum locks every 60 degrees!",
      },
      {
        id: 'merc_prop_beans',
        label: 'Lentils & Winter Beans',
        left: 74, top: 72, width: 23, height: 20,
        title: 'Apothecary Lentil & Bean Jars',
        story: 'Layered jars of crimson lentils, speckled heirloom beans, and wild rice glow warmly under the archway bulbs.',
      },
    ],
    BAKING: [
      {
        id: 'merc_prop_flour',
        label: 'Alpine Flour Sacks',
        left: 25, top: 25, width: 24, height: 20,
        title: 'Stone-Ground Pastry Flour',
        story: 'Plump stitched burlap sacks stamped with golden wheat sheaves—the exact flour Tilly uses at The Rising Spoon!',
      },
      {
        id: 'merc_prop_vanilla',
        label: 'Vanilla Extract Vial',
        left: 73, top: 47, width: 21, height: 19,
        itemId: 'MERC_VANILLA_VIAL',
        title: 'Found: Alpine Vanilla Extract!',
        story: 'A wax-sealed amber apothecary vial of pure Madagascar vanilla bean extract—you tuck it safely into your Coat Pocket!',
      },
      {
        id: 'merc_prop_spices',
        label: 'Sugar Tins & Spices',
        left: 48, top: 72, width: 26, height: 20,
        title: 'Maple Sugar & Spice Apothecary',
        story: 'Crimson sugar tins sit beside neat glass jars of Ceylon cinnamon sticks, whole nutmeg, and fragrant star anise.',
      },
    ],
    CANNED: [
      {
        id: 'merc_prop_tomatoes',
        label: 'Heirloom Tomatoes',
        left: 24, top: 24, width: 23, height: 20,
        title: 'Ruby Heirloom Tomato Jars',
        story: 'Sun-ripened summer tomatoes sealed under red gingham lids—bright as stained glass on a snowy afternoon.',
      },
      {
        id: 'merc_prop_pears',
        label: 'Spiced Pear Jar',
        left: 50, top: 47, width: 23, height: 19,
        itemId: 'MERC_PEAR_JAR',
        title: 'Found: Spiced Pear Preserve!',
        story: "A glowing amber jar of Mabel's clove-spiced orchard pears with a ribbon reading 'Sterling Family Welcome Basket'—tucked right into your Coat Pocket!",
      },
      {
        id: 'merc_prop_broth',
        label: 'Alpine Broth Tins',
        left: 74, top: 72, width: 23, height: 20,
        title: 'Brass-Labeled Alpine Broth',
        story: 'Sturdy vintage soup and alpine herb broth tins stacked like golden coins along the oak carousel shelf.',
      },
    ],
    SNACKS: [
      {
        id: 'merc_prop_pretzels',
        label: 'Pretzel Barrels',
        left: 25, top: 25, width: 24, height: 20,
        title: 'Oak Sourdough Pretzel Barrels',
        story: 'Brass-hooped mini oak barrels brimming with glossy, coarse-salted sourdough pretzel twists!',
      },
      {
        id: 'merc_prop_taffy',
        label: 'Wrapped Taffy Box',
        left: 73, top: 47, width: 23, height: 19,
        itemId: 'MERC_TAFFY_BOX',
        title: 'Found: Winter Taffy Keepsake!',
        story: 'A festive peppermint-and-maple striped taffy box tucked beside the counter treats—you slip it into your Coat Pocket for Zoey and Finn!',
      },
      {
        id: 'merc_prop_biscuits',
        label: 'Embossed Biscuit Tins',
        left: 49, top: 72, width: 25, height: 20,
        title: 'Victorian Shortbread & Biscuit Tins',
        story: 'Hinged emerald-and-gold tins filled with butter shortbread, ginger snaps, and chocolate-dipped wafers.',
      },
    ],
    HOUSEHOLD: [
      {
        id: 'merc_prop_lantern',
        label: 'Brass Storm Lanterns',
        left: 24, top: 24, width: 23, height: 21,
        title: 'Polished Brass Storm Lanterns',
        story: 'Sturdy brass hurricane lanterns built for crisp Faraday Falls snowstorms—each chimney polished to a mirror sheen.',
      },
      {
        id: 'merc_prop_oil',
        label: 'Brass Gear Oil Can',
        left: 51, top: 47, width: 22, height: 19,
        itemId: 'MERC_GEAR_OIL',
        title: 'Found: Brass Clockwork Oil!',
        story: "Jasper's pocket-sized spouted brass oiler! A single drop keeps every clockwork hinge and carousel pinion in Faraday Falls gliding effortlessly.",
      },
      {
        id: 'merc_prop_soap',
        label: 'Beeswax & Soap Blocks',
        left: 74, top: 72, width: 24, height: 20,
        title: 'Beeswax Candles & Scrub Brushes',
        story: 'Hand-dipped honey beeswax tapers, twine-wrapped pine soap blocks, and sturdy beechwood scrub brushes line the lower tier.',
      },
    ],
  };

  function getShelfPropById(propId) {
    for (const list of Object.values(SHELF_PROPS)) {
      const found = list.find((p) => p.id === propId);
      if (found) return found;
    }
    return null;
  }

  // ==================== CUSTOM ILLUSTRATED VINTAGE PAINTED SVG SHELVES ====================
  function svgWoodShelfBack(aisleId, shelfTitle, accentColor) {
    return `
      <defs>
        <linearGradient id="woodBack_${aisleId}" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0%" stop-color="#140a05" />
          <stop offset="16%" stop-color="#351d10" />
          <stop offset="50%" stop-color="#472816" />
          <stop offset="84%" stop-color="#311a0e" />
          <stop offset="100%" stop-color="#120804" />
        </linearGradient>
        <linearGradient id="plank_${aisleId}" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#965e32" />
          <stop offset="38%" stop-color="#65391b" />
          <stop offset="100%" stop-color="#271307" />
        </linearGradient>
        <!-- Cylindrical vintage painted tin/canister specular + wrap shadow -->
        <linearGradient id="tinShade_${aisleId}" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0%" stop-color="rgba(18,8,3,0.44)" />
          <stop offset="18%" stop-color="rgba(255,236,192,0.28)" />
          <stop offset="34%" stop-color="rgba(255,224,168,0.08)" />
          <stop offset="68%" stop-color="rgba(22,10,4,0.12)" />
          <stop offset="88%" stop-color="rgba(14,6,2,0.36)" />
          <stop offset="100%" stop-color="rgba(10,4,1,0.52)" />
        </linearGradient>
        <!-- Vertical recessed inner shadow patina -->
        <linearGradient id="innerInset_${aisleId}" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="rgba(20,9,3,0.38)" />
          <stop offset="14%" stop-color="rgba(255,235,190,0.08)" />
          <stop offset="84%" stop-color="rgba(20,9,3,0.05)" />
          <stop offset="100%" stop-color="rgba(12,5,2,0.46)" />
        </linearGradient>
        <!-- Burnished antique brass lids, rims & hoops -->
        <linearGradient id="brassRim_${aisleId}" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0%" stop-color="#6b4616" />
          <stop offset="22%" stop-color="#f5d98c" />
          <stop offset="48%" stop-color="#c9953c" />
          <stop offset="78%" stop-color="#8c5c1c" />
          <stop offset="100%" stop-color="#4d300d" />
        </linearGradient>
        <!-- Antique cream-to-parchment cartouche label -->
        <linearGradient id="parchmentLabel_${aisleId}" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#fdf4dc" />
          <stop offset="55%" stop-color="#f0dbb0" />
          <stop offset="100%" stop-color="#d8ba82" />
        </linearGradient>
        <!-- Hand-blown glass cylinder reflection & warm edge tint -->
        <linearGradient id="glassShine_${aisleId}" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0%" stop-color="rgba(24,12,5,0.28)" />
          <stop offset="14%" stop-color="rgba(255,248,228,0.52)" />
          <stop offset="28%" stop-color="rgba(255,244,216,0.12)" />
          <stop offset="75%" stop-color="rgba(20,10,4,0.14)" />
          <stop offset="100%" stop-color="rgba(14,7,3,0.38)" />
        </linearGradient>
        <radialGradient id="topGlow_${aisleId}" cx="50%" cy="6%" r="65%">
          <stop offset="0%" stop-color="rgba(255,228,158,0.38)" />
          <stop offset="55%" stop-color="rgba(255,190,98,0.10)" />
          <stop offset="100%" stop-color="rgba(0,0,0,0)" />
        </radialGradient>
      </defs>
      <rect x="0" y="0" width="320" height="360" fill="url(#woodBack_${aisleId})" />
      <rect x="0" y="0" width="320" height="360" fill="url(#topGlow_${aisleId})" />
      <!-- Vertical oak drum stiles -->
      <rect x="0" y="0" width="14" height="360" fill="#251309" />
      <rect x="14" y="0" width="3" height="360" fill="#825027" opacity="0.65" />
      <rect x="306" y="0" width="14" height="360" fill="#251309" />
      <rect x="303" y="0" width="3" height="360" fill="#825027" opacity="0.65" />
      <!-- Top brass category header plaque inside drum -->
      <rect x="74" y="10" width="172" height="22" rx="6" fill="#1e1109" stroke="url(#brassRim_${aisleId})" stroke-width="1.8" />
      <rect x="77" y="13" width="166" height="16" rx="4" fill="none" stroke="${accentColor}" stroke-width="0.65" opacity="0.65" />
      <text x="160" y="25" text-anchor="middle" fill="#f9e5b4" font-family="'Cinzel', Georgia, serif" font-size="11" font-weight="700" letter-spacing="1.4">${shelfTitle.toUpperCase()}</text>
      <!-- 4 tiered curved wooden shelves -->
      ${[108, 186, 264, 340]
        .map(
          (y) => `
        <path d="M 10 ${y} Q 160 ${y + 10} 310 ${y} L 310 ${y + 13} Q 160 ${y + 23} 10 ${y + 13} Z" fill="url(#plank_${aisleId})" />
        <path d="M 10 ${y} Q 160 ${y + 10} 310 ${y}" fill="none" stroke="#cf9552" stroke-width="1.2" opacity="0.72" />
        <path d="M 14 ${y + 14} Q 160 ${y + 24} 306 ${y + 14}" fill="none" stroke="rgba(0,0,0,0.62)" stroke-width="3" />
      `
        )
        .join('')}
    `;
  }

  function renderCerealSvg() {
    const box = (x, y, w, h, c1, c2, badge, stripe, lbl) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="3.2" fill="rgba(8,3,1,0.55)" />
        <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="3" fill="${c1}" stroke="#1c0e06" stroke-width="1.3" />
        <rect x="${x + 2.5}" y="${y + 2.5}" width="${w - 5}" height="${h * 0.29}" rx="1.8" fill="${c2}" />
        <rect x="${x + 2}" y="${y + h - 9}" width="${w - 4}" height="5.5" fill="${stripe}" opacity="0.82" />
        <ellipse cx="${x + w / 2}" cy="${y + h * 0.59}" rx="${w * 0.36}" ry="${h * 0.21}" fill="url(#parchmentLabel_CEREAL)" stroke="${c2}" stroke-width="1.2" />
        <circle cx="${x + w / 2}" cy="${y + h * 0.56}" r="${Math.min(w, h) * 0.1}" fill="${badge}" opacity="0.9" />
        <text x="${x + w / 2}" y="${y + h * 0.21}" text-anchor="middle" fill="#2b1408" font-family="'Cinzel', Georgia, serif" font-size="6.4" font-weight="700" letter-spacing="0.4">${lbl}</text>
        <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="3" fill="url(#tinShade_CEREAL)" opacity="0.72" />
        <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="3" fill="url(#innerInset_CEREAL)" />
        <rect x="${x + 1.2}" y="${y + 1.2}" width="${w - 2.4}" height="${h - 2.4}" rx="2.2" fill="none" stroke="rgba(255,235,190,0.22)" stroke-width="0.7" />
      </g>
    `;
    const oatCan = (x, y, w, h, body, band, lbl = 'OATS') => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="3.2" fill="rgba(8,3,1,0.58)" />
        <rect x="${x}" y="${y + 6}" width="${w}" height="${h - 6}" rx="4" fill="${body}" stroke="#1f1007" stroke-width="1.25" />
        <rect x="${x + 1}" y="${y + h * 0.36}" width="${w - 2}" height="${h * 0.32}" fill="${band}" />
        <rect x="${x + 3}" y="${y + h * 0.41}" width="${w - 6}" height="${h * 0.22}" rx="2" fill="url(#parchmentLabel_CEREAL)" stroke="#7c5624" stroke-width="0.85" />
        <text x="${x + w / 2}" y="${y + h * 0.55}" text-anchor="middle" fill="#32190a" font-family="'Cinzel', Georgia, serif" font-size="6.4" font-weight="700" letter-spacing="0.4">${lbl}</text>
        <rect x="${x}" y="${y + 6}" width="${w}" height="${h - 6}" rx="4" fill="url(#tinShade_CEREAL)" />
        <rect x="${x}" y="${y + 6}" width="${w}" height="${h - 6}" rx="4" fill="url(#innerInset_CEREAL)" />
        <ellipse cx="${x + w / 2}" cy="${y + 6}" rx="${w / 2}" ry="4.4" fill="url(#brassRim_CEREAL)" stroke="#4a2e0c" stroke-width="1.1" />
        <ellipse cx="${x + w / 2}" cy="${y + 5.2}" rx="${w * 0.36}" ry="2" fill="rgba(255,244,210,0.34)" />
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('CEREAL', 'Cereal', '#f2c14e')}
        <!-- Row 1: Vintage Lithograph Cereal Boxes -->
        ${box(24, 48, 42, 60, '#a83428', '#efd082', '#d67824', '#f6e4b6', 'FLAKES')}
        ${box(71, 44, 46, 65, '#244d78', '#f0cc75', '#d98c2b', '#b84232', 'STARRY')}
        ${box(122, 49, 43, 61, '#be7a22', '#f7e6bb', '#9e3324', '#265c44', 'HONEY')}
        ${box(170, 45, 45, 65, '#275c43', '#ebd082', '#c8582b', '#f7e8c2', 'ALPINE')}
        ${box(220, 48, 42, 61, '#752b48', '#eec674', '#c95c36', '#f2d99d', 'CRISP')}
        ${oatCan(267, 52, 30, 56, '#e3cfa2', '#9c3226', 'OATS')}
        <!-- Row 2: Cereal Boxes + Oat Canisters -->
        ${oatCan(24, 128, 34, 58, '#dfd0aa', '#214c75', 'OATS')}
        ${box(64, 125, 44, 62, '#b33b2c', '#f2d991', '#d98c24', '#244f7a', 'BRAN')}
        ${box(113, 123, 46, 65, '#c78a26', '#7d2820', '#edd07c', '#f5e4bc', 'GRAIN')}
        ${box(164, 125, 44, 63, '#2b5875', '#f0d07a', '#bd492e', '#ebd8ae', 'MALT')}
        ${oatCan(214, 128, 38, 59, '#a63326', '#d8ae52', 'OATS')}
        ${oatCan(258, 130, 38, 57, '#265740', '#e5c46a', 'ROLLED')}
        <!-- Row 3: Family Oat Canisters & Granola -->
        ${box(24, 203, 45, 62, '#285c42', '#ecc972', '#b53e28', '#f5e5bd', 'CRUNCH')}
        ${oatCan(76, 205, 42, 61, '#e6d3aa', '#912e22', 'OATS')}
        ${oatCan(124, 204, 44, 63, '#dbc18b', '#234f7a', 'STEEL')}
        ${oatCan(174, 206, 40, 61, '#e4d1a6', '#285c42', 'OATS')}
        ${box(220, 203, 44, 63, '#a83928', '#f0ca72', '#26527a', '#f2dfae', 'WHEAT')}
        ${box(268, 206, 30, 58, '#bd7e24', '#f5e6ba', '#942e20', '#285c42', 'CORN')}
        <!-- Row 4: Lower Crunch & Oat Tins -->
        ${box(28, 282, 46, 59, '#214d78', '#f0ce74', '#bd462c', '#efe0b2', 'FLAKES')}
        ${box(80, 280, 48, 62, '#a83426', '#f2d98e', '#265c43', '#f5e6bc', 'HONEY')}
        ${oatCan(134, 282, 46, 61, '#e2ca96', '#9c3224', 'OATS')}
        ${box(186, 281, 46, 61, '#295e44', '#f0cb72', '#ba4228', '#f5e6be', 'MUESLI')}
        ${oatCan(238, 283, 42, 58, '#d9ba76', '#214c75', 'BRAN')}
      </svg>
    `;
  }

  function renderDryGoodsSvg() {
    const jar = (x, y, w, h, fill, grainColor, lbl, dots = true) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.46}" ry="3" fill="rgba(8,3,1,0.55)" />
        <rect x="${x + w * 0.2}" y="${y}" width="${w * 0.6}" height="8" rx="2.2" fill="url(#brassRim_DRY_GOODS)" stroke="#3d240b" stroke-width="1" />
        <rect x="${x + w * 0.15}" y="${y + 7}" width="${w * 0.7}" height="5" rx="2" fill="#d8c39b" opacity="0.62" />
        <rect x="${x}" y="${y + 11}" width="${w}" height="${h - 11}" rx="7.5" fill="rgba(232,240,238,0.18)" stroke="rgba(246,232,196,0.52)" stroke-width="1.2" />
        <rect x="${x + 2.5}" y="${y + 17}" width="${w - 5}" height="${h - 20}" rx="5" fill="${fill}" />
        ${
          dots
            ? `<g fill="${grainColor}" opacity="0.72">
                 <circle cx="${x + w * 0.3}" cy="${y + h * 0.46}" r="2.1" />
                 <circle cx="${x + w * 0.56}" cy="${y + h * 0.41}" r="2.3" />
                 <circle cx="${x + w * 0.72}" cy="${y + h * 0.54}" r="2" />
                 <circle cx="${x + w * 0.4}" cy="${y + h * 0.69}" r="2.2" />
                 <circle cx="${x + w * 0.66}" cy="${y + h * 0.75}" r="2.1" />
                 <circle cx="${x + w * 0.32}" cy="${y + h * 0.82}" r="1.9" />
               </g>`
            : `<g stroke="${grainColor}" stroke-width="1.9" fill="none" opacity="0.76">
                 <path d="M ${x + 6} ${y + 27} q 5 -3.5 10 0 t 10 0" />
                 <path d="M ${x + 6} ${y + 37} q 5 -3.5 10 0 t 10 0" />
                 <path d="M ${x + 6} ${y + 47} q 5 -3.5 10 0 t 10 0" />
               </g>`
        }
        <rect x="${x + 1.5}" y="${y + 12}" width="${w - 3}" height="${h - 14}" rx="6.5" fill="url(#glassShine_DRY_GOODS)" />
        <rect x="${x + 1.5}" y="${y + 12}" width="${w - 3}" height="${h - 14}" rx="6.5" fill="url(#innerInset_DRY_GOODS)" />
        <rect x="${x + w * 0.1}" y="${y + h * 0.48}" width="${w * 0.8}" height="14" rx="2" fill="url(#parchmentLabel_DRY_GOODS)" stroke="#7c5624" stroke-width="0.9" />
        <rect x="${x + w * 0.1 + 1.5}" y="${y + h * 0.48 + 1.5}" width="${w * 0.8 - 3}" height="11" rx="1.2" fill="none" stroke="#b38440" stroke-width="0.5" opacity="0.7" />
        <text x="${x + w / 2}" y="${y + h * 0.48 + 9.5}" text-anchor="middle" fill="#321b0b" font-family="'Cinzel', Georgia, serif" font-size="6.1" font-weight="700" letter-spacing="0.3">${lbl}</text>
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('DRY_GOODS', 'Dry Goods', '#d9a452')}
        <!-- Row 1: Golden Pasta & Grain Apothecary Jars -->
        ${jar(22, 47, 42, 62, '#d4a644', '#9e6f1c', 'PASTA', false)}
        ${jar(70, 49, 40, 61, '#c78c36', '#8c5216', 'PENNE', false)}
        ${jar(116, 46, 44, 65, '#c29858', '#7d5622', 'BARLEY', true)}
        ${jar(166, 48, 42, 62, '#d9b86c', '#a37928', 'ORZO', false)}
        ${jar(214, 49, 40, 61, '#b85f34', '#7d2f14', 'LENTIL', true)}
        ${jar(260, 50, 38, 59, '#cbb48c', '#7a613b', 'RICE', true)}
        <!-- Row 2: Red Lentils, Chickpeas, Wild Rice -->
        ${jar(24, 125, 42, 62, '#b54e28', '#e58e4e', 'LENTIL', true)}
        ${jar(72, 123, 44, 65, '#d1b57e', '#8c6b38', 'PEAS', true)}
        ${jar(122, 126, 46, 62, '#42362e', '#bfa886', 'WILD', true)}
        ${jar(174, 124, 42, 64, '#be602e', '#e8a25e', 'SPLIT', true)}
        ${jar(222, 126, 40, 62, '#7d834e', '#c4ca88', 'GREEN', true)}
        ${jar(268, 128, 32, 59, '#d1a84e', '#94681c', 'CORN', false)}
        <!-- Row 3: Heirloom Winter Beans & Barley -->
        ${jar(22, 204, 44, 62, '#803226', '#d17e62', 'KIDNEY', true)}
        ${jar(72, 203, 44, 64, '#c7a67a', '#6e4224', 'PINTO', true)}
        ${jar(122, 205, 44, 63, '#dac8a0', '#8c744c', 'NAVY', true)}
        ${jar(172, 204, 44, 63, '#613328', '#bd7e60', 'BLACK', true)}
        ${jar(222, 204, 44, 63, '#ba8134', '#e8be6c', 'FARRO', true)}
        ${jar(271, 207, 29, 59, '#536240', '#a8ba88', 'HERB', true)}
        <!-- Row 4: Bulk Grains & Cornmeal -->
        ${jar(26, 282, 48, 59, '#d6ad46', '#9e701a', 'MEAL', true)}
        ${jar(82, 280, 48, 62, '#ba522c', '#e5965c', 'LENTIL', true)}
        ${jar(138, 281, 48, 62, '#cbb790', '#7c643e', 'WHEAT', true)}
        ${jar(194, 281, 48, 61, '#6e3528', '#c77e60', 'BEANS', true)}
        ${jar(250, 283, 44, 58, '#ba8d3c', '#e5c572', 'GRAIN', false)}
      </svg>
    `;
  }

  function renderBakingSvg() {
    const sack = (x, y, w, h, label, tint = '#e5d4b2') => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="3.2" fill="rgba(8,3,1,0.55)" />
        <path d="M ${x + 8} ${y + 10} Q ${x + w / 2} ${y} ${x + w - 8} ${y + 10} L ${x + w} ${y + h - 6} Q ${x + w / 2} ${y + h + 4} ${x} ${y + h - 6} Z" fill="${tint}" stroke="#593f22" stroke-width="1.3" />
        <path d="M ${x + 8} ${y + 10} Q ${x + w / 2} ${y} ${x + w - 8} ${y + 10} L ${x + w} ${y + h - 6} Q ${x + w / 2} ${y + h + 4} ${x} ${y + h - 6} Z" fill="url(#tinShade_BAKING)" opacity="0.6" />
        <rect x="${x + w * 0.24}" y="${y + 8}" width="${w * 0.52}" height="5" rx="2" fill="#913724" stroke="#42160c" stroke-width="0.7" />
        <ellipse cx="${x + w / 2}" cy="${y + h * 0.56}" rx="${w * 0.36}" ry="${h * 0.21}" fill="url(#parchmentLabel_BAKING)" stroke="#9e6d28" stroke-width="1" />
        <text x="${x + w / 2}" y="${y + h * 0.6}" text-anchor="middle" fill="#3c200d" font-family="'Cinzel', Georgia, serif" font-size="7.4" font-weight="700" letter-spacing="0.4">${label}</text>
      </g>
    `;
    const tin = (x, y, w, h, c1, lbl) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="3.2" fill="rgba(8,3,1,0.58)" />
        <rect x="${x}" y="${y + 5}" width="${w}" height="${h - 5}" rx="3.5" fill="${c1}" stroke="#1f0f07" stroke-width="1.25" />
        <rect x="${x}" y="${y + 5}" width="${w}" height="${h - 5}" rx="3.5" fill="url(#tinShade_BAKING)" />
        <rect x="${x}" y="${y + 5}" width="${w}" height="${h - 5}" rx="3.5" fill="url(#innerInset_BAKING)" />
        <rect x="${x - 1}" y="${y}" width="${w + 2}" height="7.5" rx="2.5" fill="url(#brassRim_BAKING)" stroke="#4f330d" stroke-width="1" />
        <rect x="${x + 3.5}" y="${y + h * 0.34}" width="${w - 7}" height="${h * 0.36}" rx="2.5" fill="url(#parchmentLabel_BAKING)" stroke="#7c5624" stroke-width="0.9" />
        <rect x="${x + 5.2}" y="${y + h * 0.34 + 1.8}" width="${w - 10.4}" height="${h * 0.36 - 3.6}" rx="1.5" fill="none" stroke="#b38440" stroke-width="0.55" opacity="0.72" />
        <text x="${x + w / 2}" y="${y + h * 0.56}" text-anchor="middle" fill="#2e1709" font-family="'Cinzel', Georgia, serif" font-size="6.9" font-weight="700" letter-spacing="0.35">${lbl}</text>
      </g>
    `;
    const bottle = (x, y, w, h, liquid, cap = '#a33324') => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.45}" ry="2.8" fill="rgba(8,3,1,0.55)" />
        <rect x="${x + w * 0.32}" y="${y}" width="${w * 0.36}" height="7" rx="1.5" fill="${cap}" stroke="#36130b" stroke-width="0.8" />
        <rect x="${x + w * 0.35}" y="${y + 6}" width="${w * 0.3}" height="10" fill="${liquid}" stroke="#241108" stroke-width="1" />
        <rect x="${x}" y="${y + 15}" width="${w}" height="${h - 15}" rx="5" fill="${liquid}" stroke="#1f0e06" stroke-width="1.2" />
        <rect x="${x + 1}" y="${y + 16}" width="${w - 2}" height="${h - 17}" rx="4.2" fill="url(#glassShine_BAKING)" />
        <rect x="${x + 1}" y="${y + 16}" width="${w - 2}" height="${h - 17}" rx="4.2" fill="url(#innerInset_BAKING)" />
        <rect x="${x + 3}" y="${y + h * 0.47}" width="${w - 6}" height="16" rx="2" fill="url(#parchmentLabel_BAKING)" stroke="#8c5f24" stroke-width="0.85" />
        <line x1="${x + 6}" y1="${y + h * 0.47 + 6}" x2="${x + w - 6}" y2="${y + h * 0.47 + 6}" stroke="#4e2e14" stroke-width="1.2" />
        <line x1="${x + 7}" y1="${y + h * 0.47 + 11}" x2="${x + w - 7}" y2="${y + h * 0.47 + 11}" stroke="#9c5b24" stroke-width="0.95" />
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('BAKING', 'Baking', '#f5c76b')}
        <!-- Row 1: Stitched Flour Sacks & Vintage Sugar Tins -->
        ${sack(22, 48, 52, 60, 'FLOUR', '#eadbc0')}
        ${sack(80, 47, 52, 62, 'PASTRY', '#e0ceaa')}
        ${tin(138, 52, 42, 58, '#9e3124', 'SUGAR')}
        ${tin(186, 52, 42, 58, '#23543e', 'COCOA')}
        ${sack(234, 48, 56, 60, 'WHEAT', '#e2cfa8')}
        <!-- Row 2: Vanilla Bottles & Vintage Baking Tins -->
        ${bottle(24, 128, 28, 58, '#542610', '#a83424')}
        ${bottle(58, 128, 28, 58, '#421d0a', '#c99638')}
        ${tin(94, 130, 44, 57, '#b04124', 'MAPLE')}
        ${tin(144, 130, 44, 57, '#244b70', 'SODA')}
        ${bottle(196, 126, 30, 61, '#612b10', '#ab3224')}
        ${bottle(232, 128, 28, 59, '#381908', '#d4a644')}
        ${bottle(266, 130, 26, 56, '#6e3414', '#9e3224')}
        <!-- Row 3: Labeled Spice Apothecary Jars -->
        ${bottle(24, 212, 32, 54, '#8c421c', '#b88030')}
        ${bottle(62, 212, 32, 54, '#a65c24', '#b88030')}
        ${bottle(100, 212, 32, 54, '#70341a', '#b88030')}
        ${bottle(138, 212, 32, 54, '#b57c24', '#b88030')}
        ${bottle(176, 212, 32, 54, '#632c16', '#b88030')}
        ${tin(216, 206, 40, 60, '#9e3426', 'ICING')}
        ${tin(262, 208, 36, 57, '#bd8224', 'YEAST')}
        <!-- Row 4: Bulk Flour & Sugar Reserve -->
        ${sack(26, 282, 58, 59, 'FLOUR', '#e8d9ba')}
        ${tin(92, 284, 46, 58, '#9e3124', 'SUGAR')}
        ${sack(146, 282, 58, 60, 'OATS', '#decba2')}
        ${tin(212, 284, 44, 58, '#26543f', 'COCOA')}
        ${bottle(264, 286, 28, 54, '#542610', '#c99638')}
      </svg>
    `;
  }

  function renderCannedSvg() {
    const mason = (x, y, w, h, color, highlight, lid = '#b03428', lbl = 'FRUIT') => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.46}" ry="3" fill="rgba(8,3,1,0.55)" />
        <rect x="${x + w * 0.14}" y="${y}" width="${w * 0.72}" height="9" rx="3" fill="${lid}" stroke="#36140e" stroke-width="1" />
        <rect x="${x + w * 0.1}" y="${y + 8}" width="${w * 0.8}" height="4.2" rx="1.5" fill="url(#brassRim_CANNED)" stroke="#4f330d" stroke-width="0.7" />
        <rect x="${x}" y="${y + 11}" width="${w}" height="${h - 11}" rx="7.5" fill="${color}" stroke="#241108" stroke-width="1.2" />
        <circle cx="${x + w * 0.36}" cy="${y + h * 0.42}" r="${w * 0.19}" fill="${highlight}" opacity="0.52" />
        <circle cx="${x + w * 0.65}" cy="${y + h * 0.66}" r="${w * 0.17}" fill="${highlight}" opacity="0.4" />
        <rect x="${x + 1.5}" y="${y + 12}" width="${w - 3}" height="${h - 14}" rx="6.5" fill="url(#glassShine_CANNED)" />
        <rect x="${x + 1.5}" y="${y + 12}" width="${w - 3}" height="${h - 14}" rx="6.5" fill="url(#innerInset_CANNED)" />
        <rect x="${x + 4}" y="${y + h * 0.48}" width="${w - 8}" height="15" rx="2" fill="url(#parchmentLabel_CANNED)" stroke="#7c5624" stroke-width="0.9" />
        <rect x="${x + 5.5}" y="${y + h * 0.48 + 1.5}" width="${w - 11}" height="12" rx="1.2" fill="none" stroke="#b38440" stroke-width="0.5" opacity="0.7" />
        <text x="${x + w / 2}" y="${y + h * 0.48 + 10}" text-anchor="middle" fill="#32190a" font-family="'Cinzel', Georgia, serif" font-size="6.1" font-weight="700" letter-spacing="0.3">${lbl}</text>
      </g>
    `;
    const tinCan = (x, y, w, h, bandColor, lbl) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="3.2" fill="rgba(8,3,1,0.58)" />
        <rect x="${x}" y="${y + 4}" width="${w}" height="${h - 4}" rx="3.2" fill="#bfa986" stroke="#2c1d12" stroke-width="1.2" />
        <rect x="${x + 1}" y="${y + 10}" width="${w - 2}" height="${h - 17}" fill="${bandColor}" />
        <rect x="${x}" y="${y + 4}" width="${w}" height="${h - 4}" rx="3.2" fill="url(#tinShade_CANNED)" />
        <rect x="${x}" y="${y + 4}" width="${w}" height="${h - 4}" rx="3.2" fill="url(#innerInset_CANNED)" />
        <ellipse cx="${x + w / 2}" cy="${y + 4}" rx="${w / 2}" ry="3.6" fill="url(#brassRim_CANNED)" stroke="#4f330d" stroke-width="0.95" />
        <rect x="${x + 3.5}" y="${y + h * 0.36}" width="${w - 7}" height="17" rx="2.2" fill="url(#parchmentLabel_CANNED)" stroke="#7c5624" stroke-width="0.85" />
        <rect x="${x + 5}" y="${y + h * 0.36 + 1.6}" width="${w - 10}" height="13.8" rx="1.2" fill="none" stroke="#b38440" stroke-width="0.5" opacity="0.72" />
        <text x="${x + w / 2}" y="${y + h * 0.36 + 11.2}" text-anchor="middle" fill="#2c1709" font-family="'Cinzel', Georgia, serif" font-size="6.3" font-weight="700" letter-spacing="0.3">${lbl}</text>
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('CANNED', 'Canned', '#e57350')}
        <!-- Row 1: Ruby Heirloom Tomato Jars -->
        ${mason(22, 48, 42, 61, '#9e241d', '#f26a4e', '#b8382a', 'TOMATO')}
        ${mason(70, 48, 42, 61, '#ad2b20', '#f57656', '#285c42', 'ROMA')}
        ${mason(118, 46, 44, 64, '#941f1a', '#e8583e', '#b8382a', 'SAUCE')}
        ${mason(168, 48, 42, 62, '#a82d20', '#f27250', '#c79238', 'PLUM')}
        ${mason(216, 48, 42, 61, '#99221c', '#ed6646', '#b8382a', 'TOMATO')}
        ${mason(264, 50, 34, 58, '#a62c22', '#f27250', '#285c42', 'JAM')}
        <!-- Row 2: Golden Spiced Pears & Orchard Preserves -->
        ${mason(24, 126, 42, 61, '#c28826', '#f7d87c', '#ad3226', 'PEAR')}
        ${mason(72, 125, 44, 63, '#cc952e', '#fae292', '#26543f', 'SPICED')}
        ${mason(122, 124, 48, 65, '#d49f34', '#fce8a2', '#c79238', 'PEARS')}
        ${mason(176, 125, 44, 63, '#ba7924', '#f2cb68', '#ad3226', 'PEACH')}
        ${mason(226, 126, 42, 61, '#7a2740', '#cf6280', '#cfa244', 'BERRY')}
        ${tinCan(273, 130, 28, 56, '#265740', 'PEAR')}
        <!-- Row 3: Alpine Broth & Soup Tins -->
        ${tinCan(24, 206, 42, 60, '#25543e', 'BROTH')}
        ${tinCan(72, 206, 42, 60, '#9e3324', 'TOMATO')}
        ${tinCan(120, 205, 44, 62, '#244b70', 'CHOWD')}
        ${tinCan(170, 205, 44, 62, '#b06d20', 'BROTH')}
        ${tinCan(220, 206, 42, 60, '#25543e', 'HERB')}
        ${tinCan(267, 208, 32, 57, '#912c22', 'STEW')}
        <!-- Row 4: Lower Preserve Jars & Broth Tins -->
        ${tinCan(26, 283, 46, 58, '#9e3324', 'BROTH')}
        ${mason(78, 281, 44, 61, '#c48b26', '#f7da80', '#285c42', 'CIDER')}
        ${tinCan(128, 282, 46, 60, '#244b70', 'SOUP')}
        ${mason(180, 281, 44, 61, '#9e241d', '#f26b50', '#c79238', 'SALSA')}
        ${tinCan(230, 283, 46, 58, '#285c42', 'BROTH')}
      </svg>
    `;
  }

  function renderSnacksSvg() {
    const barrel = (x, y, w, h) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.46}" ry="3.2" fill="rgba(8,3,1,0.58)" />
        <!-- Glossy salted pretzels peeking out top -->
        <g stroke="#96541e" stroke-width="3.2" fill="none">
          <circle cx="${x + w * 0.34}" cy="${y + 8}" r="7" />
          <circle cx="${x + w * 0.62}" cy="${y + 6}" r="7" />
          <circle cx="${x + w * 0.48}" cy="${y + 11}" r="6.5" />
        </g>
        <g fill="#f7ead0" opacity="0.85">
          <circle cx="${x + w * 0.32}" cy="${y + 5}" r="0.9" />
          <circle cx="${x + w * 0.61}" cy="${y + 3.5}" r="0.9" />
          <circle cx="${x + w * 0.49}" cy="${y + 9}" r="0.9" />
        </g>
        <path d="M ${x + 4} ${y + 12} Q ${x - 2} ${y + h * 0.56} ${x + 6} ${y + h} L ${x + w - 6} ${y + h} Q ${x + w + 2} ${y + h * 0.56} ${x + w - 4} ${y + 12} Z" fill="#703e1a" stroke="#241106" stroke-width="1.35" />
        <line x1="${x + w * 0.34}" y1="${y + 13}" x2="${x + w * 0.34}" y2="${y + h}" stroke="#3e200c" stroke-width="1.15" />
        <line x1="${x + w * 0.66}" y1="${y + 13}" x2="${x + w * 0.66}" y2="${y + h}" stroke="#3e200c" stroke-width="1.15" />
        <path d="M ${x + 4} ${y + 12} Q ${x - 2} ${y + h * 0.56} ${x + 6} ${y + h} L ${x + w - 6} ${y + h} Q ${x + w + 2} ${y + h * 0.56} ${x + w - 4} ${y + 12} Z" fill="url(#tinShade_SNACKS)" opacity="0.72" />
        <rect x="${x + 2}" y="${y + 21}" width="${w - 4}" height="5" rx="1" fill="url(#brassRim_SNACKS)" stroke="#4a2e0c" stroke-width="0.85" />
        <rect x="${x + 3}" y="${y + h - 14}" width="${w - 6}" height="5" rx="1" fill="url(#brassRim_SNACKS)" stroke="#4a2e0c" stroke-width="0.85" />
      </g>
    `;
    const taffyBox = (x, y, w, h, c1, c2, lbl) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="3.2" fill="rgba(8,3,1,0.58)" />
        <!-- Vintage lacquered cylindrical confectionery tin -->
        <rect x="${x}" y="${y + 5}" width="${w}" height="${h - 5}" rx="4.5" fill="${c1}" stroke="#221007" stroke-width="1.25" />
        <!-- Soft vintage vertical candy stripes -->
        <rect x="${x + w * 0.16}" y="${y + 6}" width="${w * 0.12}" height="${h - 7}" fill="${c2}" opacity="0.46" />
        <rect x="${x + w * 0.44}" y="${y + 6}" width="${w * 0.12}" height="${h - 7}" fill="${c2}" opacity="0.46" />
        <rect x="${x + w * 0.72}" y="${y + 6}" width="${w * 0.12}" height="${h - 7}" fill="${c2}" opacity="0.46" />
        <!-- Cylindrical metallic lighting & subtle inner edge patina -->
        <rect x="${x}" y="${y + 5}" width="${w}" height="${h - 5}" rx="4.5" fill="url(#tinShade_SNACKS)" />
        <rect x="${x}" y="${y + 5}" width="${w}" height="${h - 5}" rx="4.5" fill="url(#innerInset_SNACKS)" />
        <!-- Antique burnished brass canister lid -->
        <rect x="${x - 1}" y="${y}" width="${w + 2}" height="7.2" rx="2.8" fill="url(#brassRim_SNACKS)" stroke="#4a2d0c" stroke-width="1" />
        <line x1="${x + 3}" y1="${y + 2.2}" x2="${x + w - 3}" y2="${y + 2.2}" stroke="rgba(255,244,210,0.48)" stroke-width="0.85" />
        <!-- Embossed vintage parchment cartouche plaque with serif lettering -->
        <rect x="${x + 3.5}" y="${y + h * 0.34}" width="${w - 7}" height="19" rx="3" fill="url(#parchmentLabel_SNACKS)" stroke="#7c5422" stroke-width="1" />
        <rect x="${x + 5.2}" y="${y + h * 0.34 + 1.8}" width="${w - 10.4}" height="15.4" rx="1.8" fill="none" stroke="#b5833b" stroke-width="0.6" opacity="0.8" />
        <text x="${x + w / 2}" y="${y + h * 0.34 + 12.2}" text-anchor="middle" fill="#36180a" font-family="'Cinzel', Georgia, serif" font-size="${w < 36 ? 5.9 : 7.0}" font-weight="700" letter-spacing="0.45">${lbl}</text>
      </g>
    `;
    const biscuitTin = (x, y, w, h, c1, trim, lbl) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="3.2" fill="rgba(8,3,1,0.58)" />
        <!-- Vintage embossed hinged tin body -->
        <rect x="${x}" y="${y + 5.5}" width="${w}" height="${h - 5.5}" rx="4" fill="${c1}" stroke="#1f0f07" stroke-width="1.25" />
        <rect x="${x + 2.5}" y="${y + 9}" width="${w - 5}" height="${h - 12}" rx="2.5" fill="none" stroke="${trim}" stroke-width="0.7" opacity="0.45" />
        <rect x="${x}" y="${y + 5.5}" width="${w}" height="${h - 5.5}" rx="4" fill="url(#tinShade_SNACKS)" />
        <rect x="${x}" y="${y + 5.5}" width="${w}" height="${h - 5.5}" rx="4" fill="url(#innerInset_SNACKS)" />
        <!-- Burnished brass lid -->
        <rect x="${x - 1}" y="${y}" width="${w + 2}" height="7.5" rx="2.6" fill="url(#brassRim_SNACKS)" stroke="#4c300d" stroke-width="1" />
        <line x1="${x + 3}" y1="${y + 2.3}" x2="${x + w - 3}" y2="${y + 2.3}" stroke="rgba(255,246,214,0.5)" stroke-width="0.85" />
        <!-- Oval Victorian parchment medallion with serif title -->
        <ellipse cx="${x + w / 2}" cy="${y + h * 0.56}" rx="${w * 0.41}" ry="${h * 0.23}" fill="url(#parchmentLabel_SNACKS)" stroke="#8c6226" stroke-width="1.1" />
        <ellipse cx="${x + w / 2}" cy="${y + h * 0.56}" rx="${w * 0.36}" ry="${h * 0.18}" fill="none" stroke="#c49444" stroke-width="0.55" opacity="0.78" />
        <text x="${x + w / 2}" y="${y + h * 0.595}" text-anchor="middle" fill="#321809" font-family="'Cinzel', Georgia, serif" font-size="${lbl.length > 7 ? 5.6 : 6.7}" font-weight="700" letter-spacing="0.3">${lbl}</text>
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('SNACKS', 'Snacks', '#f2a65a')}
        <!-- Row 1: Pretzel Barrels & Vintage Confectionery Tins -->
        ${barrel(22, 48, 52, 60)}
        ${barrel(80, 48, 52, 60)}
        ${taffyBox(138, 52, 46, 57, '#9e2e28', '#f5e2ba', 'TAFFY')}
        ${taffyBox(190, 52, 46, 57, '#245944', '#ebd082', 'MINT')}
        ${biscuitTin(242, 50, 52, 58, '#22496e', '#e3bc62', 'WAFER')}
        <!-- Row 2: Vintage Taffy Canisters & Biscuit Tins -->
        ${biscuitTin(24, 128, 50, 59, '#8f2c24', '#ebc76a', 'BISCUIT')}
        ${taffyBox(80, 128, 46, 59, '#b57222', '#f7e7be', 'MAPLE')}
        ${barrel(132, 126, 52, 61)}
        ${taffyBox(190, 128, 48, 59, '#9e2f3c', '#f5dde0', 'TAFFY')}
        ${taffyBox(244, 130, 48, 57, '#245270', '#efe0b4', 'FUDGE')}
        <!-- Row 3: Victorian Biscuit Tins -->
        ${biscuitTin(24, 206, 54, 60, '#23523d', '#e8c160', 'SHORTBREAD')}
        ${biscuitTin(84, 206, 54, 60, '#993026', '#edc96e', 'GINGER')}
        ${biscuitTin(144, 205, 56, 62, '#1f4668', '#eac464', 'BISCUITS')}
        ${taffyBox(206, 207, 44, 59, '#732c48', '#f2d39c', 'TAFFY')}
        ${barrel(256, 208, 42, 57)}
        <!-- Row 4: Lower Pretzel Barrels & Sweet Tins -->
        ${barrel(26, 282, 56, 59)}
        ${taffyBox(90, 284, 48, 58, '#9e2e28', '#f5e2ba', 'TAFFY')}
        ${biscuitTin(146, 282, 56, 60, '#255940', '#e8c160', 'COOKIES')}
        ${biscuitTin(210, 283, 52, 59, '#9e581f', '#efd078', 'NUTS')}
        ${taffyBox(268, 285, 30, 55, '#244d70', '#f2e4bd', 'MINT')}
      </svg>
    `;
  }

  function renderHouseholdSvg() {
    const lantern = (x, y, w, h) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.44}" ry="3" fill="rgba(8,3,1,0.58)" />
        <path d="M ${x + w * 0.25} ${y + 12} Q ${x + w * 0.5} ${y - 2} ${x + w * 0.75} ${y + 12}" fill="none" stroke="url(#brassRim_HOUSEHOLD)" stroke-width="2.2" />
        <rect x="${x + w * 0.24}" y="${y + 10}" width="${w * 0.52}" height="7" rx="2" fill="url(#brassRim_HOUSEHOLD)" stroke="#4a310e" stroke-width="1" />
        <rect x="${x + w * 0.16}" y="${y + 17}" width="${w * 0.68}" height="${h - 30}" rx="5" fill="rgba(255,214,118,0.36)" stroke="url(#brassRim_HOUSEHOLD)" stroke-width="2" />
        <ellipse cx="${x + w * 0.5}" cy="${y + h * 0.52}" rx="${w * 0.16}" ry="${h * 0.16}" fill="#fff1a6" />
        <ellipse cx="${x + w * 0.5}" cy="${y + h * 0.54}" rx="${w * 0.08}" ry="${h * 0.09}" fill="#ffaa2b" />
        <rect x="${x + w * 0.16}" y="${y + 17}" width="${w * 0.68}" height="${h - 30}" rx="5" fill="url(#glassShine_HOUSEHOLD)" opacity="0.65" />
        <rect x="${x + w * 0.1}" y="${y + h - 13}" width="${w * 0.8}" height="13" rx="3" fill="url(#brassRim_HOUSEHOLD)" stroke="#4a310e" stroke-width="1.2" />
      </g>
    `;
    const candles = (x, y, w, h) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.46}" ry="2.8" fill="rgba(8,3,1,0.52)" />
        ${[0, 1, 2]
          .map((i) => {
            const cx = x + i * (w / 3) + 2;
            const ch = h - (i === 1 ? 0 : 8);
            const cy = y + (h - ch);
            return `
              <line x1="${cx + 5}" y1="${cy - 4}" x2="${cx + 5}" y2="${cy}" stroke="#2b190d" stroke-width="1.2" />
              <rect x="${cx}" y="${cy}" width="10" height="${ch}" rx="2" fill="${i === 1 ? '#e5be54' : '#d6aa40'}" stroke="#694914" stroke-width="1" />
              <rect x="${cx}" y="${cy}" width="10" height="${ch}" rx="2" fill="url(#tinShade_HOUSEHOLD)" opacity="0.55" />
            `;
          })
          .join('')}
        <rect x="${x}" y="${y + h * 0.62}" width="${w - 2}" height="5" rx="1" fill="#8c3926" stroke="#3d150c" stroke-width="0.7" />
      </g>
    `;
    const soap = (x, y, w, h, color) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="3" fill="rgba(8,3,1,0.52)" />
        <rect x="${x}" y="${y + 10}" width="${w}" height="${h - 10}" rx="4" fill="${color}" stroke="#544028" stroke-width="1.2" />
        <rect x="${x}" y="${y + 10}" width="${w}" height="${h - 10}" rx="4" fill="url(#innerInset_HOUSEHOLD)" opacity="0.75" />
        <rect x="${x + 2}" y="${y}" width="${w - 4}" height="14" rx="3" fill="#e6d9ba" stroke="#614c30" stroke-width="1.1" />
        <line x1="${x + w / 2}" y1="${y}" x2="${x + w / 2}" y2="${y + h}" stroke="#8f6738" stroke-width="1.5" />
        <rect x="${x + 5}" y="${y + h * 0.44}" width="${w - 10}" height="12" rx="2" fill="url(#parchmentLabel_HOUSEHOLD)" stroke="#8c6228" stroke-width="0.75" />
        <text x="${x + w / 2}" y="${y + h * 0.44 + 8.5}" text-anchor="middle" fill="#3a200e" font-family="'Cinzel', Georgia, serif" font-size="6" font-weight="700">SOAP</text>
      </g>
    `;
    const brush = (x, y, w, h) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.48}" ry="2.8" fill="rgba(8,3,1,0.52)" />
        <rect x="${x}" y="${y + h - 18}" width="${w}" height="18" rx="3" fill="#bd955c" stroke="#523718" stroke-width="1.1" />
        <g stroke="#705024" stroke-width="1">
          <line x1="${x + 6}" y1="${y + h - 17}" x2="${x + 6}" y2="${y + h}" />
          <line x1="${x + 12}" y1="${y + h - 17}" x2="${x + 12}" y2="${y + h}" />
          <line x1="${x + 18}" y1="${y + h - 17}" x2="${x + 18}" y2="${y + h}" />
          <line x1="${x + 24}" y1="${y + h - 17}" x2="${x + 24}" y2="${y + h}" />
          <line x1="${x + 30}" y1="${y + h - 17}" x2="${x + 30}" y2="${y + h}" />
        </g>
        <rect x="${x - 2}" y="${y + h - 28}" width="${w + 4}" height="12" rx="4" fill="#7d4a20" stroke="#301809" stroke-width="1.2" />
        <rect x="${x - 2}" y="${y + h - 28}" width="${w + 4}" height="12" rx="4" fill="url(#tinShade_HOUSEHOLD)" opacity="0.6" />
        <path d="M ${x + 6} ${y + h - 28} Q ${x + w / 2} ${y + h - 42} ${x + w - 6} ${y + h - 28}" fill="none" stroke="#633615" stroke-width="4" />
      </g>
    `;
    const oilCan = (x, y, w, h) => `
      <g>
        <ellipse cx="${x + w / 2}" cy="${y + h + 1}" rx="${w * 0.44}" ry="2.8" fill="rgba(8,3,1,0.55)" />
        <path d="M ${x + w * 0.5} ${y + 2} L ${x + w * 0.5} ${y + 24}" stroke="url(#brassRim_HOUSEHOLD)" stroke-width="3" stroke-linecap="round" />
        <path d="M ${x + 4} ${y + h} L ${x + w * 0.36} ${y + 22} L ${x + w * 0.64} ${y + 22} L ${x + w - 4} ${y + h} Z" fill="url(#brassRim_HOUSEHOLD)" stroke="#4a2e0c" stroke-width="1.3" />
        <ellipse cx="${x + w * 0.5}" cy="${y + h - 12}" rx="${w * 0.24}" ry="6" fill="#ffeba6" opacity="0.38" />
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('HOUSEHOLD', 'Household', '#e6c26e')}
        <!-- Row 1: Brass Storm Lanterns & Beeswax Candles -->
        ${lantern(22, 46, 42, 63)}
        ${lantern(70, 46, 42, 63)}
        ${candles(120, 50, 36, 59)}
        ${candles(164, 50, 36, 59)}
        ${lantern(208, 46, 42, 63)}
        ${lantern(256, 48, 38, 60)}
        <!-- Row 2: Brass Oil Can, Soap Blocks & Candles -->
        ${soap(24, 136, 44, 51, '#ccc49e')}
        ${soap(74, 136, 44, 51, '#b8c49e')}
        ${oilCan(130, 128, 42, 60)}
        ${candles(182, 128, 36, 59)}
        ${soap(226, 136, 46, 51, '#dacaa8')}
        ${oilCan(276, 132, 24, 54)}
        <!-- Row 3: Soap Blocks & Beechwood Scrub Brushes -->
        ${brush(24, 212, 40, 54)}
        ${brush(72, 212, 40, 54)}
        ${soap(122, 215, 46, 51, '#dcd0b4')}
        ${soap(174, 215, 46, 51, '#b0c29a')}
        ${candles(226, 208, 36, 58)}
        ${brush(268, 214, 32, 52)}
        <!-- Row 4: Lower Lanterns, Tapers & Brushes -->
        ${lantern(26, 280, 44, 61)}
        ${brush(80, 286, 42, 55)}
        ${soap(132, 290, 48, 51, '#d6c8a4')}
        ${candles(190, 282, 38, 59)}
        ${lantern(238, 281, 44, 60)}
      </svg>
    `;
  }

  function renderShelfArtworkSvg(aisleId) {
    switch (aisleId) {
      case 'DRY_GOODS':
        return renderDryGoodsSvg();
      case 'BAKING':
        return renderBakingSvg();
      case 'CANNED':
        return renderCannedSvg();
      case 'SNACKS':
        return renderSnacksSvg();
      case 'HOUSEHOLD':
        return renderHouseholdSvg();
      case 'CEREAL':
      default:
        return renderCerealSvg();
    }
  }

  function renderShelfFaceHtml(aisleId, state, faceClass = '') {
    const props = SHELF_PROPS[aisleId] || [];
    const propButtons = props
      .map((p) => {
        const isCollectible = !!p.itemId;
        const collected = isCollectible && (state.inventory.includes(p.itemId) || state.usedItems.includes(p.itemId));
        const cls = ['merc-shelf-prop'];
        if (isCollectible && !collected) cls.push('is-treasure');
        if (collected) cls.push('is-collected');
        if (state.showHotspotLabels) cls.push('is-debug');
        return `
          <button
            class="${cls.join(' ')}"
            style="left:${p.left}%;top:${p.top}%;width:${p.width}%;height:${p.height}%"
            data-merc-prop="${p.id}"
            aria-label="${p.label}"
            title="${p.label}"
          >
            ${isCollectible && !collected ? '<span class="merc-prop-glint" aria-hidden="true">✦</span>' : ''}
            ${collected ? '<span class="merc-prop-check" aria-hidden="true">✓</span>' : ''}
            <span class="merc-prop-tag">${p.label}</span>
          </button>
        `;
      })
      .join('');

    return `
      <div class="merc-shelf-face ${faceClass}" data-shelf-aisle="${aisleId}">
        ${renderShelfArtworkSvg(aisleId)}
        <div class="merc-shelf-props-layer">${propButtons}</div>
      </div>
    `;
  }

  function renderMercantileOverlayHtml(state, spinState) {
    const activeAisle = state.groceryAisle || 'CEREAL';
    const aisles = (FW.data && FW.data.GROCERY_AISLES) || [];
    const aisleMeta = aisles.find((a) => a.id === activeAisle) || { label: 'Cereal' };
    const isSpinning = !!spinState?.isSpinning;
    const prevAisle = spinState?.prevAisle || null;
    const dir = spinState?.direction >= 0 ? 'fwd' : 'rev';

    const facesHtml =
      isSpinning && prevAisle && prevAisle !== activeAisle
        ? renderShelfFaceHtml(prevAisle, state, `is-exiting dir-${dir}`) +
          renderShelfFaceHtml(activeAisle, state, `is-entering dir-${dir}`)
        : renderShelfFaceHtml(activeAisle, state, 'is-steady');

    const registerHtml = REGISTER_BUTTONS.map((b) => {
      const active = b.id === activeAisle;
      return `
        <button
          class="merc-register-btn ${active ? 'is-active' : ''}"
          style="left:${b.left}%;top:${b.top}%;width:${b.width}%;height:${b.height}%"
          data-aisle="${b.id}"
          aria-label="Aisle Control: ${b.label}"
          title="Spin to ${b.label}"
        >
          <span class="merc-register-lamp"></span>
        </button>
      `;
    }).join('');

    return `
      <div class="merc-layer">
        <!-- Clipped strictly inside the central brass-and-wood archway (avoids gears, produce & cash register) -->
        <div class="merc-archway-clip">
          <div class="merc-archway-box ${isSpinning ? 'is-spinning' : ''}">
            <div class="merc-drum-stage">
              ${facesHtml}
            </div>
            <div class="merc-cylinder-shading" aria-hidden="true"></div>
            <div class="merc-turntable-arrows ${isSpinning ? 'is-visible' : ''}" aria-hidden="true">
              <span>⟲</span><span>⟳</span>
            </div>
          </div>
        </div>

        <!-- Live "Today's Selection:" Chalkboard Sync on the right wall -->
        <div class="merc-chalkboard-live ${isSpinning ? 'is-updating' : ''}" aria-live="polite">
          <span class="merc-chalk-text">${aisleMeta.label}</span>
        </div>

        <!-- Clickable brass Aisle Control cash register buttons -->
        <div class="merc-register-layer">
          ${registerHtml}
        </div>
      </div>
    `;
  }

  Object.assign(FW, {
    MERC_REGISTER_BUTTONS: REGISTER_BUTTONS,
    MERC_SHELF_PROPS: SHELF_PROPS,
    getShelfPropById,
    renderMercantileOverlayHtml,
  });
})(window);
