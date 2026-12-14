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

  // ==================== CUSTOM ILLUSTRATED SVG SHELVES ====================
  function svgWoodShelfBack(aisleId, shelfTitle, accentColor) {
    return `
      <defs>
        <linearGradient id="woodBack_${aisleId}" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0%" stop-color="#1b0f08" />
          <stop offset="16%" stop-color="#3c2212" />
          <stop offset="50%" stop-color="#4e2d18" />
          <stop offset="84%" stop-color="#392011" />
          <stop offset="100%" stop-color="#160c06" />
        </linearGradient>
        <linearGradient id="plank_${aisleId}" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#8c562c" />
          <stop offset="45%" stop-color="#603618" />
          <stop offset="100%" stop-color="#2c1609" />
        </linearGradient>
        <linearGradient id="glassShine_${aisleId}" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0%" stop-color="rgba(255,255,255,0.45)" />
          <stop offset="35%" stop-color="rgba(255,255,255,0.06)" />
          <stop offset="100%" stop-color="rgba(0,0,0,0.22)" />
        </linearGradient>
        <radialGradient id="topGlow_${aisleId}" cx="50%" cy="6%" r="65%">
          <stop offset="0%" stop-color="rgba(255,232,165,0.42)" />
          <stop offset="55%" stop-color="rgba(255,196,105,0.10)" />
          <stop offset="100%" stop-color="rgba(0,0,0,0)" />
        </radialGradient>
      </defs>
      <rect x="0" y="0" width="320" height="360" fill="url(#woodBack_${aisleId})" />
      <rect x="0" y="0" width="320" height="360" fill="url(#topGlow_${aisleId})" />
      <!-- Vertical oak drum stiles -->
      <rect x="0" y="0" width="14" height="360" fill="#2c170b" />
      <rect x="14" y="0" width="3" height="360" fill="#7c4c24" opacity="0.65" />
      <rect x="306" y="0" width="14" height="360" fill="#2c170b" />
      <rect x="303" y="0" width="3" height="360" fill="#7c4c24" opacity="0.65" />
      <!-- Top brass category header strip inside drum -->
      <rect x="78" y="10" width="164" height="22" rx="6" fill="#23140b" stroke="${accentColor}" stroke-width="1.6" />
      <text x="160" y="25" text-anchor="middle" fill="#f9e5b4" font-family="Cinzel, Georgia, serif" font-size="11.5" font-weight="700" letter-spacing="1.2">${shelfTitle.toUpperCase()}</text>
      <!-- 4 tiered curved wooden shelves -->
      ${[108, 186, 264, 340]
        .map(
          (y) => `
        <path d="M 10 ${y} Q 160 ${y + 10} 310 ${y} L 310 ${y + 13} Q 160 ${y + 23} 10 ${y + 13} Z" fill="url(#plank_${aisleId})" />
        <path d="M 10 ${y} Q 160 ${y + 10} 310 ${y}" fill="none" stroke="#c88d4b" stroke-width="1.2" opacity="0.7" />
        <path d="M 14 ${y + 14} Q 160 ${y + 24} 306 ${y + 14}" fill="none" stroke="rgba(0,0,0,0.6)" stroke-width="3" />
      `
        )
        .join('')}
    `;
  }

  function renderCerealSvg() {
    const box = (x, y, w, h, c1, c2, badge, stripe) => `
      <g>
        <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="3" fill="${c1}" stroke="#1f1108" stroke-width="1.4" />
        <rect x="${x + 3}" y="${y + 3}" width="${w - 6}" height="${h * 0.3}" rx="2" fill="${c2}" />
        <rect x="${x + 2}" y="${y + h - 10}" width="${w - 4}" height="6" fill="${stripe}" opacity="0.85" />
        <circle cx="${x + w / 2}" cy="${y + h * 0.62}" r="${Math.min(w, h) * 0.22}" fill="#fff3d1" stroke="${c2}" stroke-width="1.5" />
        <circle cx="${x + w / 2}" cy="${y + h * 0.62}" r="${Math.min(w, h) * 0.13}" fill="${badge}" />
        <rect x="${x + 3}" y="${y + 2}" width="4" height="${h - 4}" fill="rgba(255,255,255,0.18)" />
      </g>
    `;
    const oatCan = (x, y, w, h, body, band) => `
      <g>
        <rect x="${x}" y="${y + 6}" width="${w}" height="${h - 6}" rx="4" fill="${body}" stroke="#24140a" stroke-width="1.3" />
        <ellipse cx="${x + w / 2}" cy="${y + 6}" rx="${w / 2}" ry="4.5" fill="#d9b25f" stroke="#5c3e14" stroke-width="1.2" />
        <rect x="${x + 1}" y="${y + h * 0.4}" width="${w - 2}" height="${h * 0.28}" fill="${band}" />
        <circle cx="${x + w / 2}" cy="${y + h * 0.54}" r="6.5" fill="#f9ecc8" />
        <path d="M ${x + w / 2 - 3} ${y + h * 0.54} Q ${x + w / 2} ${y + h * 0.46} ${x + w / 2 + 3} ${y + h * 0.54}" stroke="#b07c27" stroke-width="1.5" fill="none" />
        <rect x="${x + 3}" y="${y + 8}" width="4" height="${h - 10}" fill="rgba(255,255,255,0.22)" />
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('CEREAL', 'Cereal', '#f2c14e')}
        <!-- Row 1: Vintage Cereal Boxes -->
        ${box(24, 48, 42, 60, '#c63b2b', '#f6c844', '#e07b22', '#fff1c1')}
        ${box(71, 44, 46, 65, '#255c99', '#ffd15c', '#f4a236', '#e85d44')}
        ${box(122, 49, 43, 61, '#d98a22', '#fff0be', '#b83c2a', '#296b4e')}
        ${box(170, 45, 45, 65, '#2c7250', '#f7d16a', '#e36432', '#fff3cf')}
        ${box(220, 48, 42, 61, '#8c3358', '#f9c75a', '#e86a42', '#ffd980')}
        ${oatCan(267, 52, 30, 56, '#f2e0b6', '#b83c2a')}
        <!-- Row 2: Cereal Boxes + Oat Canisters -->
        ${oatCan(24, 128, 34, 58, '#efe0bc', '#235a8c')}
        ${box(64, 125, 44, 62, '#d84732', '#ffe082', '#f2a024', '#265c96')}
        ${box(113, 123, 46, 65, '#e8a62a', '#8c2b22', '#ffd76b', '#fff4cc')}
        ${box(164, 125, 44, 63, '#316a8c', '#f8d46c', '#d95436', '#f2e1b8')}
        ${oatCan(214, 128, 38, 59, '#c73a2b', '#e6b84c')}
        ${oatCan(258, 130, 38, 57, '#2a6349', '#f3cb63')}
        <!-- Row 3: Family Oat Canisters & Granola -->
        ${box(24, 203, 45, 62, '#2d6b4c', '#f6cd5a', '#cf482e', '#fdf0c7')}
        ${oatCan(76, 205, 42, 61, '#f4e3bc', '#a63426')}
        ${oatCan(124, 204, 44, 63, '#e8cf97', '#265c8f')}
        ${oatCan(174, 206, 40, 61, '#f3e1b4', '#2d6b4c')}
        ${box(220, 203, 44, 63, '#c8422b', '#f8cf5c', '#2b5f8e', '#fae8b6')}
        ${box(268, 206, 30, 58, '#d48d24', '#fff0bf', '#a83324', '#2d6b4c')}
        <!-- Row 4: Lower Crunch & Oat Tins -->
        ${box(28, 282, 46, 59, '#23588e', '#ffd460', '#db5234', '#f8e6b4')}
        ${box(80, 280, 48, 62, '#c83b29', '#fae084', '#2a6b4c', '#fff0c2')}
        ${oatCan(134, 282, 46, 61, '#f0d8a2', '#b83c2a')}
        ${box(186, 281, 46, 61, '#2f6e4e', '#f8d05e', '#d64c2e', '#fff0c4')}
        ${oatCan(238, 283, 42, 58, '#e6c57a', '#24588a')}
      </svg>
    `;
  }

  function renderDryGoodsSvg() {
    const jar = (x, y, w, h, fill, grainColor, lidColor, dots = true) => `
      <g>
        <rect x="${x + w * 0.22}" y="${y}" width="${w * 0.56}" height="8" rx="2" fill="${lidColor}" stroke="#2d1a0b" stroke-width="1.1" />
        <rect x="${x + w * 0.16}" y="${y + 7}" width="${w * 0.68}" height="5" rx="2" fill="#d9c6a3" opacity="0.7" />
        <rect x="${x}" y="${y + 11}" width="${w}" height="${h - 11}" rx="7" fill="rgba(230,242,248,0.22)" stroke="rgba(255,244,218,0.55)" stroke-width="1.3" />
        <rect x="${x + 2.5}" y="${y + 18}" width="${w - 5}" height="${h - 21}" rx="5" fill="${fill}" />
        ${
          dots
            ? `<g fill="${grainColor}" opacity="0.78">
                 <circle cx="${x + w * 0.3}" cy="${y + h * 0.48}" r="2.2" />
                 <circle cx="${x + w * 0.55}" cy="${y + h * 0.42}" r="2.4" />
                 <circle cx="${x + w * 0.72}" cy="${y + h * 0.54}" r="2.1" />
                 <circle cx="${x + w * 0.4}" cy="${y + h * 0.68}" r="2.3" />
                 <circle cx="${x + w * 0.65}" cy="${y + h * 0.74}" r="2.2" />
                 <circle cx="${x + w * 0.32}" cy="${y + h * 0.82}" r="2" />
               </g>`
            : `<g stroke="${grainColor}" stroke-width="2" fill="none" opacity="0.8">
                 <path d="M ${x + 6} ${y + 28} q 5 -4 10 0 t 10 0" />
                 <path d="M ${x + 6} ${y + 38} q 5 -4 10 0 t 10 0" />
                 <path d="M ${x + 6} ${y + 48} q 5 -4 10 0 t 10 0" />
               </g>`
        }
        <rect x="${x + w * 0.14}" y="${y + h * 0.5}" width="${w * 0.72}" height="12" rx="2" fill="#f5e6c4" stroke="#7c5626" stroke-width="0.9" />
        <line x1="${x + w * 0.24}" y1="${y + h * 0.5 + 6}" x2="${x + w * 0.76}" y2="${y + h * 0.5 + 6}" stroke="#4e3216" stroke-width="1.4" />
        <rect x="${x + 2}" y="${y + 13}" width="${w - 4}" height="${h - 15}" rx="6" fill="url(#glassShine_DRY_GOODS)" />
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('DRY_GOODS', 'Dry Goods', '#d9a452')}
        <!-- Row 1: Golden Pasta & Grain Apothecary Jars -->
        ${jar(22, 47, 42, 62, '#e2b64c', '#b58020', '#a66f28', false)}
        ${jar(70, 49, 40, 61, '#d89b3c', '#9e5d18', '#b88332', false)}
        ${jar(116, 46, 44, 65, '#cfa663', '#8c6228', '#8f5e24', true)}
        ${jar(166, 48, 42, 62, '#e5c678', '#b88a32', '#b37d2c', false)}
        ${jar(214, 49, 40, 61, '#c86a3a', '#8c3618', '#9c6826', true)}
        ${jar(260, 50, 38, 59, '#d8c29a', '#8a6f45', '#875722', true)}
        <!-- Row 2: Red Lentils, Chickpeas, Wild Rice -->
        ${jar(24, 125, 42, 62, '#c8582e', '#f29b58', '#a36c28', true)}
        ${jar(72, 123, 44, 65, '#dfc48c', '#9e7a42', '#ba8636', true)}
        ${jar(122, 126, 46, 62, '#4a3d34', '#c9b492', '#b5802e', true)}
        ${jar(174, 124, 42, 64, '#d16b34', '#f7b16a', '#9c6622', true)}
        ${jar(222, 126, 40, 62, '#8b9158', '#d2d896', '#a8722a', true)}
        ${jar(268, 128, 32, 59, '#e0b858', '#a87820', '#966020', false)}
        <!-- Row 3: Heirloom Winter Beans & Barley -->
        ${jar(22, 204, 44, 62, '#8f392b', '#e08b6e', '#a66f28', true)}
        ${jar(72, 203, 44, 64, '#d6b68a', '#7c4c2a', '#b88332', true)}
        ${jar(122, 205, 44, 63, '#e8d7b0', '#9c8356', '#946122', true)}
        ${jar(172, 204, 44, 63, '#6e3b2e', '#c98a6b', '#b37d2c', true)}
        ${jar(222, 204, 44, 63, '#c98d3c', '#f5cb78', '#a16a26', true)}
        ${jar(271, 207, 29, 59, '#5e6e48', '#b8c996', '#8f5b20', true)}
        <!-- Row 4: Bulk Grains & Cornmeal -->
        ${jar(26, 282, 48, 59, '#e6bd4e', '#b5821e', '#a66f28', true)}
        ${jar(82, 280, 48, 62, '#c95c32', '#f2a468', '#b88332', true)}
        ${jar(138, 281, 48, 62, '#d8c59e', '#8c7248', '#966222', true)}
        ${jar(194, 281, 48, 61, '#7a3c2e', '#d68b6c', '#b37d2c', true)}
        ${jar(250, 283, 44, 58, '#c79a44', '#f2d380', '#9c6826', false)}
      </svg>
    `;
  }

  function renderBakingSvg() {
    const sack = (x, y, w, h, label, tint = '#efe1c2') => `
      <g>
        <path d="M ${x + 8} ${y + 10} Q ${x + w / 2} ${y} ${x + w - 8} ${y + 10} L ${x + w} ${y + h - 6} Q ${x + w / 2} ${y + h + 4} ${x} ${y + h - 6} Z" fill="${tint}" stroke="#6b4e2b" stroke-width="1.4" />
        <rect x="${x + w * 0.24}" y="${y + 8}" width="${w * 0.52}" height="5" rx="2" fill="#a8432d" />
        <ellipse cx="${x + w / 2}" cy="${y + h * 0.56}" rx="${w * 0.34}" ry="${h * 0.2}" fill="#fff7e2" stroke="#b37e32" stroke-width="1" />
        <text x="${x + w / 2}" y="${y + h * 0.6}" text-anchor="middle" fill="#4f2d14" font-family="Cinzel, Georgia, serif" font-size="8" font-weight="700">${label}</text>
      </g>
    `;
    const tin = (x, y, w, h, c1, c2, lbl) => `
      <g>
        <rect x="${x}" y="${y + 5}" width="${w}" height="${h - 5}" rx="3" fill="${c1}" stroke="#29150a" stroke-width="1.3" />
        <rect x="${x - 1}" y="${y}" width="${w + 2}" height="7" rx="2" fill="#e5c16c" stroke="#6b4b16" stroke-width="1.1" />
        <rect x="${x + 4}" y="${y + h * 0.36}" width="${w - 8}" height="${h * 0.34}" rx="2" fill="${c2}" />
        <text x="${x + w / 2}" y="${y + h * 0.58}" text-anchor="middle" fill="#2b1709" font-family="Nunito, sans-serif" font-size="7.5" font-weight="800">${lbl}</text>
      </g>
    `;
    const bottle = (x, y, w, h, liquid, cap = '#b83c2a') => `
      <g>
        <rect x="${x + w * 0.32}" y="${y}" width="${w * 0.36}" height="7" rx="1.5" fill="${cap}" />
        <rect x="${x + w * 0.35}" y="${y + 6}" width="${w * 0.3}" height="10" fill="${liquid}" stroke="#2b160a" stroke-width="1" />
        <rect x="${x}" y="${y + 15}" width="${w}" height="${h - 15}" rx="5" fill="${liquid}" stroke="#241208" stroke-width="1.3" />
        <rect x="${x + 3}" y="${y + h * 0.48}" width="${w - 6}" height="16" rx="2" fill="#f7ead0" stroke="#9e6d28" stroke-width="0.9" />
        <line x1="${x + 6}" y1="${y + h * 0.48 + 6}" x2="${x + w - 6}" y2="${y + h * 0.48 + 6}" stroke="#4e2e14" stroke-width="1.4" />
        <line x1="${x + 7}" y1="${y + h * 0.48 + 11}" x2="${x + w - 7}" y2="${y + h * 0.48 + 11}" stroke="#9c5b24" stroke-width="1.1" />
        <rect x="${x + 3}" y="${y + 18}" width="3.5" height="${h - 22}" fill="rgba(255,255,255,0.28)" />
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('BAKING', 'Baking', '#f5c76b')}
        <!-- Row 1: Stitched Flour Sacks & Sugar Tins -->
        ${sack(22, 48, 52, 60, 'FLOUR', '#f2e5c9')}
        ${sack(80, 47, 52, 62, 'PASTRY', '#e8d7b3')}
        ${tin(138, 52, 42, 58, '#b8382a', '#f8e6bd', 'SUGAR')}
        ${tin(186, 52, 42, 58, '#286147', '#f7e4b6', 'COCOA')}
        ${sack(234, 48, 56, 60, 'WHEAT', '#ebd9b5')}
        <!-- Row 2: Vanilla Bottles & Spice Jars -->
        ${bottle(24, 128, 28, 58, '#5c2c12', '#c83c2b')}
        ${bottle(58, 128, 28, 58, '#4a210d', '#d9a441')}
        ${tin(94, 130, 44, 57, '#c74b2b', '#fae9c2', 'MAPLE')}
        ${tin(144, 130, 44, 57, '#295782', '#f7e6bd', 'SODA')}
        ${bottle(196, 126, 30, 61, '#6b3114', '#c9382b')}
        ${bottle(232, 128, 28, 59, '#3d1c0a', '#e3b84f')}
        ${bottle(266, 130, 26, 56, '#7a3b18', '#b83c2a')}
        <!-- Row 3: Labeled Spice Apothecary Jars -->
        ${bottle(24, 212, 32, 54, '#9c4b22', '#c78c38')}
        ${bottle(62, 212, 32, 54, '#b8682a', '#c78c38')}
        ${bottle(100, 212, 32, 54, '#7d3a1e', '#c78c38')}
        ${bottle(138, 212, 32, 54, '#c78a28', '#c78c38')}
        ${bottle(176, 212, 32, 54, '#6e321a', '#c78c38')}
        ${tin(216, 206, 40, 60, '#b53b2c', '#f8e8c1', 'ICING')}
        ${tin(262, 208, 36, 57, '#d9982c', '#fff0c8', 'YEAST')}
        <!-- Row 4: Bulk Flour & Sugar Reserve -->
        ${sack(26, 282, 58, 59, 'FLOUR', '#f0e2c3')}
        ${tin(92, 284, 46, 58, '#b8382a', '#f9e9c4', 'SUGAR')}
        ${sack(146, 282, 58, 60, 'OATS', '#e6d3ac')}
        ${tin(212, 284, 44, 58, '#2b6149', '#f7e5bb', 'COCOA')}
        ${bottle(264, 286, 28, 54, '#5c2c12', '#d9a441')}
      </svg>
    `;
  }

  function renderCannedSvg() {
    const mason = (x, y, w, h, color, highlight, lid = '#c83a2b') => `
      <g>
        <rect x="${x + w * 0.14}" y="${y}" width="${w * 0.72}" height="9" rx="3" fill="${lid}" stroke="#3d1712" stroke-width="1.1" />
        <rect x="${x + w * 0.1}" y="${y + 8}" width="${w * 0.8}" height="4" rx="1.5" fill="#e6c36c" />
        <rect x="${x}" y="${y + 11}" width="${w}" height="${h - 11}" rx="7" fill="${color}" stroke="#2b1409" stroke-width="1.3" />
        <circle cx="${x + w * 0.36}" cy="${y + h * 0.44}" r="${w * 0.2}" fill="${highlight}" opacity="0.65" />
        <circle cx="${x + w * 0.65}" cy="${y + h * 0.65}" r="${w * 0.18}" fill="${highlight}" opacity="0.5" />
        <rect x="${x + 4}" y="${y + h * 0.5}" width="${w - 8}" height="14" rx="2" fill="#f7ead0" stroke="#8c5f24" stroke-width="0.9" />
        <line x1="${x + 8}" y1="${y + h * 0.5 + 7}" x2="${x + w - 8}" y2="${y + h * 0.5 + 7}" stroke="#4e2c14" stroke-width="1.4" />
        <rect x="${x + 2}" y="${y + 13}" width="${w - 4}" height="${h - 15}" rx="6" fill="url(#glassShine_CANNED)" />
      </g>
    `;
    const tinCan = (x, y, w, h, bandColor, lbl) => `
      <g>
        <rect x="${x}" y="${y + 4}" width="${w}" height="${h - 4}" rx="3" fill="#c9b99b" stroke="#362719" stroke-width="1.2" />
        <ellipse cx="${x + w / 2}" cy="${y + 4}" rx="${w / 2}" ry="3.5" fill="#e8ddc8" stroke="#6b5842" stroke-width="1" />
        <rect x="${x + 1}" y="${y + 11}" width="${w - 2}" height="${h - 19}" fill="${bandColor}" />
        <rect x="${x + 4}" y="${y + h * 0.38}" width="${w - 8}" height="15" rx="2" fill="#f8ecd2" />
        <text x="${x + w / 2}" y="${y + h * 0.38 + 10.5}" text-anchor="middle" fill="#2c1a0d" font-family="Nunito, sans-serif" font-size="7.2" font-weight="800">${lbl}</text>
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('CANNED', 'Canned', '#e57350')}
        <!-- Row 1: Ruby Heirloom Tomato Jars -->
        ${mason(22, 48, 42, 61, '#b82a22', '#ff6f52', '#d44232')}
        ${mason(70, 48, 42, 61, '#c73226', '#ff7b5c', '#2d6b4c')}
        ${mason(118, 46, 44, 64, '#ab241e', '#f55d42', '#d44232')}
        ${mason(168, 48, 42, 62, '#c43426', '#ff7854', '#d9a441')}
        ${mason(216, 48, 42, 61, '#b02720', '#ff6b4a', '#d44232')}
        ${mason(264, 50, 34, 58, '#c23428', '#ff7854', '#2d6b4c')}
        <!-- Row 2: Golden Spiced Pears & Orchard Preserves -->
        ${mason(24, 126, 42, 61, '#d89a2c', '#ffe082', '#c83a2b')}
        ${mason(72, 125, 44, 63, '#e3a834', '#ffea99', '#2b6149')}
        ${mason(122, 124, 48, 65, '#e8b33c', '#fff0a8', '#d9a441')}
        ${mason(176, 125, 44, 63, '#cf8828', '#ffd670', '#c83a2b')}
        ${mason(226, 126, 42, 61, '#8c2f4a', '#df6d8a', '#e3b84f')}
        ${tinCan(273, 130, 28, 56, '#2e664b', 'PEAR')}
        <!-- Row 3: Alpine Broth & Soup Tins -->
        ${tinCan(24, 206, 42, 60, '#2a6148', 'BROTH')}
        ${tinCan(72, 206, 42, 60, '#b83c2a', 'TOMATO')}
        ${tinCan(120, 205, 44, 62, '#285680', 'CHOWD')}
        ${tinCan(170, 205, 44, 62, '#c77c24', 'BROTH')}
        ${tinCan(220, 206, 42, 60, '#2a6148', 'HERB')}
        ${tinCan(267, 208, 32, 57, '#a83428', 'STEW')}
        <!-- Row 4: Lower Preserve Jars & Broth Tins -->
        ${tinCan(26, 283, 46, 58, '#b83c2a', 'BROTH')}
        ${mason(78, 281, 44, 61, '#d99c2c', '#ffe285', '#2d6b4c')}
        ${tinCan(128, 282, 46, 60, '#295782', 'SOUP')}
        ${mason(180, 281, 44, 61, '#b82a22', '#ff7054', '#d9a441')}
        ${tinCan(230, 283, 46, 58, '#2d6b4c', 'BROTH')}
      </svg>
    `;
  }

  function renderSnacksSvg() {
    const barrel = (x, y, w, h) => `
      <g>
        <!-- Pretzels peeking out top -->
        <g stroke="#a86224" stroke-width="3.2" fill="none">
          <circle cx="${x + w * 0.34}" cy="${y + 8}" r="7" />
          <circle cx="${x + w * 0.62}" cy="${y + 6}" r="7" />
          <circle cx="${x + w * 0.48}" cy="${y + 11}" r="6.5" />
        </g>
        <path d="M ${x + 4} ${y + 12} Q ${x - 2} ${y + h * 0.56} ${x + 6} ${y + h} L ${x + w - 6} ${y + h} Q ${x + w + 2} ${y + h * 0.56} ${x + w - 4} ${y + 12} Z" fill="#7c4720" stroke="#2c1608" stroke-width="1.4" />
        <line x1="${x + w * 0.34}" y1="${y + 13}" x2="${x + w * 0.34}" y2="${y + h}" stroke="#4a2810" stroke-width="1.2" />
        <line x1="${x + w * 0.66}" y1="${y + 13}" x2="${x + w * 0.66}" y2="${y + h}" stroke="#4a2810" stroke-width="1.2" />
        <rect x="${x + 2}" y="${y + 22}" width="${w - 4}" height="5" fill="#d9ad52" stroke="#5c3e14" stroke-width="0.9" />
        <rect x="${x + 3}" y="${y + h - 14}" width="${w - 6}" height="5" fill="#d9ad52" stroke="#5c3e14" stroke-width="0.9" />
      </g>
    `;
    const taffyBox = (x, y, w, h, c1, c2, lbl) => `
      <g>
        <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="4" fill="${c1}" stroke="#2b140a" stroke-width="1.3" />
        <rect x="${x + 6}" y="${y}" width="6" height="${h}" fill="${c2}" opacity="0.85" />
        <rect x="${x + 18}" y="${y}" width="6" height="${h}" fill="${c2}" opacity="0.85" />
        <rect x="${x + 30}" y="${y}" width="6" height="${h}" fill="${c2}" opacity="0.85" />
        <rect x="${x + 4}" y="${y + h * 0.32}" width="${w - 8}" height="18" rx="3" fill="#fff4d6" stroke="#9e6d24" stroke-width="1.1" />
        <text x="${x + w / 2}" y="${y + h * 0.32 + 12}" text-anchor="middle" fill="#4f2214" font-family="Cinzel, Georgia, serif" font-size="7.5" font-weight="800">${lbl}</text>
      </g>
    `;
    const biscuitTin = (x, y, w, h, c1, trim, lbl) => `
      <g>
        <rect x="${x}" y="${y + 5}" width="${w}" height="${h - 5}" rx="4" fill="${c1}" stroke="#241309" stroke-width="1.3" />
        <rect x="${x - 1}" y="${y}" width="${w + 2}" height="7" rx="2.5" fill="${trim}" stroke="#593c14" stroke-width="1" />
        <ellipse cx="${x + w / 2}" cy="${y + h * 0.56}" rx="${w * 0.38}" ry="${h * 0.22}" fill="#f9ecc8" stroke="${trim}" stroke-width="1.3" />
        <text x="${x + w / 2}" y="${y + h * 0.6}" text-anchor="middle" fill="#3b2010" font-family="Nunito, sans-serif" font-size="7.4" font-weight="800">${lbl}</text>
      </g>
    `;
    return `
      <svg viewBox="0 0 320 360" preserveAspectRatio="none" class="merc-shelf-svg" aria-hidden="true">
        ${svgWoodShelfBack('SNACKS', 'Snacks', '#f2a65a')}
        <!-- Row 1: Pretzel Barrels & Taffy Boxes -->
        ${barrel(22, 48, 52, 60)}
        ${barrel(80, 48, 52, 60)}
        ${taffyBox(138, 52, 46, 57, '#c73a32', '#fff1d0', 'TAFFY')}
        ${taffyBox(190, 52, 46, 57, '#2d7055', '#f7d16c', 'MINT')}
        ${biscuitTin(242, 50, 52, 58, '#285680', '#e8c166', 'WAFER')}
        <!-- Row 2: Wrapped Taffy & Biscuit Tins -->
        ${biscuitTin(24, 128, 50, 59, '#a6332a', '#f2cd6b', 'BISCUIT')}
        ${taffyBox(80, 128, 46, 59, '#d98c2b', '#fff3cc', 'MAPLE')}
        ${barrel(132, 126, 52, 61)}
        ${taffyBox(190, 128, 48, 59, '#c93c4a', '#ffeef0', 'TAFFY')}
        ${taffyBox(244, 130, 48, 57, '#2d688a', '#f7e5b4', 'FUDGE')}
        <!-- Row 3: Victorian Biscuit Tins -->
        ${biscuitTin(24, 206, 54, 60, '#286147', '#f0c862', 'SHORTBREAD')}
        ${biscuitTin(84, 206, 54, 60, '#b53a2c', '#f5d273', 'GINGER')}
        ${biscuitTin(144, 205, 56, 62, '#24527a', '#f2cc68', 'BISCUITS')}
        ${taffyBox(206, 207, 44, 59, '#8c3556', '#ffdca2', 'TAFFY')}
        ${barrel(256, 208, 42, 57)}
        <!-- Row 4: Lower Pretzel & Sweet Tins -->
        ${barrel(26, 282, 56, 59)}
        ${taffyBox(90, 284, 48, 58, '#c73a32', '#fff1d0', 'TAFFY')}
        ${biscuitTin(146, 282, 56, 60, '#2d6b4c', '#f0c862', 'COOKIES')}
        ${biscuitTin(210, 283, 52, 59, '#b86824', '#f7d87c', 'NUTS')}
        ${taffyBox(268, 285, 30, 55, '#2b5d85', '#f9ecc4', 'MINT')}
      </svg>
    `;
  }

  function renderHouseholdSvg() {
    const lantern = (x, y, w, h) => `
      <g>
        <path d="M ${x + w * 0.25} ${y + 12} Q ${x + w * 0.5} ${y - 2} ${x + w * 0.75} ${y + 12}" fill="none" stroke="#d9aa4c" stroke-width="2.2" />
        <rect x="${x + w * 0.24}" y="${y + 10}" width="${w * 0.52}" height="7" rx="2" fill="#c99638" stroke="#4a310e" stroke-width="1" />
        <rect x="${x + w * 0.16}" y="${y + 17}" width="${w * 0.68}" height="${h - 30}" rx="5" fill="rgba(255,220,120,0.42)" stroke="#c99638" stroke-width="2" />
        <ellipse cx="${x + w * 0.5}" cy="${y + h * 0.52}" rx="${w * 0.16}" ry="${h * 0.16}" fill="#fff3b0" />
        <ellipse cx="${x + w * 0.5}" cy="${y + h * 0.54}" rx="${w * 0.08}" ry="${h * 0.09}" fill="#ffae33" />
        <rect x="${x + w * 0.1}" y="${y + h - 13}" width="${w * 0.8}" height="13" rx="3" fill="#b8842e" stroke="#4a310e" stroke-width="1.2" />
      </g>
    `;
    const candles = (x, y, w, h) => `
      <g>
        ${[0, 1, 2]
          .map((i) => {
            const cx = x + i * (w / 3) + 2;
            const ch = h - (i === 1 ? 0 : 8);
            const cy = y + (h - ch);
            return `
              <line x1="${cx + 5}" y1="${cy - 4}" x2="${cx + 5}" y2="${cy}" stroke="#2b190d" stroke-width="1.2" />
              <rect x="${cx}" y="${cy}" width="10" height="${ch}" rx="2" fill="${i === 1 ? '#f2c95c' : '#e6b848'}" stroke="#755218" stroke-width="1" />
            `;
          })
          .join('')}
        <rect x="${x}" y="${y + h * 0.62}" width="${w - 2}" height="5" fill="#9c422c" />
      </g>
    `;
    const soap = (x, y, w, h, color) => `
      <g>
        <rect x="${x}" y="${y + 10}" width="${w}" height="${h - 10}" rx="4" fill="${color}" stroke="#5c472d" stroke-width="1.2" />
        <rect x="${x + 2}" y="${y}" width="${w - 4}" height="14" rx="3" fill="#efe3c6" stroke="#6b5435" stroke-width="1.1" />
        <line x1="${x + w / 2}" y1="${y}" x2="${x + w / 2}" y2="${y + h}" stroke="#9e7442" stroke-width="1.6" />
        <rect x="${x + 5}" y="${y + h * 0.45}" width="${w - 10}" height="10" rx="2" fill="#fff7e2" opacity="0.85" />
      </g>
    `;
    const brush = (x, y, w, h) => `
      <g>
        <rect x="${x}" y="${y + h - 18}" width="${w}" height="18" rx="3" fill="#c79e63" stroke="#5c3f1c" stroke-width="1.1" />
        <g stroke="#7a582b" stroke-width="1">
          <line x1="${x + 6}" y1="${y + h - 17}" x2="${x + 6}" y2="${y + h}" />
          <line x1="${x + 12}" y1="${y + h - 17}" x2="${x + 12}" y2="${y + h}" />
          <line x1="${x + 18}" y1="${y + h - 17}" x2="${x + 18}" y2="${y + h}" />
          <line x1="${x + 24}" y1="${y + h - 17}" x2="${x + 24}" y2="${y + h}" />
          <line x1="${x + 30}" y1="${y + h - 17}" x2="${x + 30}" y2="${y + h}" />
        </g>
        <rect x="${x - 2}" y="${y + h - 28}" width="${w + 4}" height="12" rx="4" fill="#8c5426" stroke="#361c0b" stroke-width="1.2" />
        <path d="M ${x + 6} ${y + h - 28} Q ${x + w / 2} ${y + h - 42} ${x + w - 6} ${y + h - 28}" fill="none" stroke="#6e3e19" stroke-width="4" />
      </g>
    `;
    const oilCan = (x, y, w, h) => `
      <g>
        <path d="M ${x + w * 0.5} ${y + 2} L ${x + w * 0.5} ${y + 24}" stroke="#f2ca68" stroke-width="3" stroke-linecap="round" />
        <path d="M ${x + 4} ${y + h} L ${x + w * 0.36} ${y + 22} L ${x + w * 0.64} ${y + 22} L ${x + w - 4} ${y + h} Z" fill="#d49e38" stroke="#4f330e" stroke-width="1.3" />
        <ellipse cx="${x + w * 0.5}" cy="${y + h - 12}" rx="${w * 0.24}" ry="6" fill="#ffeba6" opacity="0.5" />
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
        ${soap(24, 136, 44, 51, '#d8d0a8')}
        ${soap(74, 136, 44, 51, '#c4d1a8')}
        ${oilCan(130, 128, 42, 60)}
        ${candles(182, 128, 36, 59)}
        ${soap(226, 136, 46, 51, '#e6d6b5')}
        ${oilCan(276, 132, 24, 54)}
        <!-- Row 3: Soap Blocks & Beechwood Scrub Brushes -->
        ${brush(24, 212, 40, 54)}
        ${brush(72, 212, 40, 54)}
        ${soap(122, 215, 46, 51, '#e8dbc0')}
        ${soap(174, 215, 46, 51, '#bdd0a6')}
        ${candles(226, 208, 36, 58)}
        ${brush(268, 214, 32, 52)}
        <!-- Row 4: Lower Lanterns, Tapers & Brushes -->
        ${lantern(26, 280, 44, 61)}
        ${brush(80, 286, 42, 55)}
        ${soap(132, 290, 48, 51, '#e3d4b0')}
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
