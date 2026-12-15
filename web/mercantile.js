(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});

  // Exact pixel-measured bounds (%) of the central rotating wooden shelf bay inside the 1672x941 painted scenes
  const ARCHWAY_BOX = {
    left: 47.4,
    top: 23.6,
    width: 24.0,
    height: 42.6,
  };

  // Exact pixel-measured positions of the 6 brass rows (amber lamp + label text) on the sloped "Aisle Control" cash register
  const REGISTER_BUTTONS = [
    { id: 'CEREAL', label: 'Cereal', left: 75.8, top: 62.2, width: 6.2, height: 2.8, lampLeft: 18 },
    { id: 'DRY_GOODS', label: 'Dry Goods', left: 75.6, top: 65.0, width: 6.8, height: 2.8, lampLeft: 17 },
    { id: 'BAKING', label: 'Baking', left: 74.8, top: 67.8, width: 6.4, height: 2.8, lampLeft: 18 },
    { id: 'CANNED', label: 'Canned', left: 74.3, top: 70.7, width: 6.6, height: 2.8, lampLeft: 18 },
    { id: 'SNACKS', label: 'Snacks', left: 73.8, top: 73.7, width: 6.6, height: 2.8, lampLeft: 18 },
    { id: 'HOUSEHOLD', label: 'Household', left: 73.8, top: 76.8, width: 7.4, height: 2.9, lampLeft: 17 },
  ];

  // Interactive props positioned directly over real painted items inside each aisle's central shelf bay (0..100% of ARCHWAY_BOX)
  const SHELF_PROPS = {
    CEREAL: [
      {
        id: 'merc_prop_cornflakes',
        label: 'Corn Flakes & Honey O’s',
        left: 25, top: 15, width: 32, height: 18,
        title: 'Corn Flakes & Honey O’s',
        story: 'Crisp golden flakes and alpine clover-honey loops—Mabel swears they stay crunchy even in a Faraday Falls blizzard!',
      },
      {
        id: 'merc_prop_boxtop',
        label: 'Golden Box-Top',
        left: 50, top: 53, width: 30, height: 17,
        itemId: 'MERC_BOXTOP_TOKEN',
        title: 'Found: Golden Cereal Box-Top!',
        story: "Tucked behind the Honey Bunches box glints a 1954 brass prize token with Mabel's Rotating Aisle Ledger etched on the back!",
      },
      {
        id: 'merc_prop_oats',
        label: 'Granola & Oat Squares',
        left: 33, top: 72, width: 32, height: 17,
        title: 'Alpine Granola & Oat Squares',
        story: 'Hearty toasted mountain oats, bran flakes, and honey granola stacked neat as railway timetables.',
      },
    ],
    DRY_GOODS: [
      {
        id: 'merc_prop_pasta',
        label: 'Apothecary Grain Jars',
        left: 42, top: 28, width: 42, height: 22,
        title: 'Glass Jars of Rice, Lentils & Oats',
        story: 'Hand-blown glass apothecary jars filled with wild rice, heirloom beans, orange lentils, and rolled oats glow warmly beneath the archway bulbs.',
      },
      {
        id: 'merc_prop_pantry_tag',
        label: 'Copper Gear Tag',
        left: 58, top: 52, width: 30, height: 18,
        itemId: 'MERC_PANTRY_TAG',
        title: "Found: Jasper's Pantry Gear Tag!",
        story: "Wedged neatly between the Quinoa and Couscous tins is Jasper's stamped copper calibration tag explaining how the 6-sector rotating drum locks every 60 degrees!",
      },
      {
        id: 'merc_prop_beans',
        label: 'Honey & Maple Syrup',
        left: 72, top: 86, width: 42, height: 18,
        title: 'Olive Oil, Wild Honey & Maple Syrup',
        story: 'Amber bottles of Faraday Falls wildflower honey, maple syrup, and cold-pressed olive oil line the lowest oak shelf.',
      },
    ],
    BAKING: [
      {
        id: 'merc_prop_flour',
        label: 'All-Purpose & Cake Flour',
        left: 30, top: 15, width: 38, height: 18,
        title: 'Stone-Ground Pastry & Bread Flours',
        story: 'Plump paper sacks of all-purpose, cake, and bread flour stamped with golden wheat—the exact flour Tilly uses at The Rising Spoon!',
      },
      {
        id: 'merc_prop_vanilla',
        label: 'Vanilla Extract Vial',
        left: 26, top: 71, width: 34, height: 17,
        itemId: 'MERC_VANILLA_VIAL',
        title: 'Found: Alpine Vanilla Extract!',
        story: 'A wax-sealed amber apothecary vial of pure Madagascar vanilla bean extract—you tuck it safely into your Coat Pocket!',
      },
      {
        id: 'merc_prop_spices',
        label: 'Chocolate Chips & Sprinkles',
        left: 66, top: 52, width: 38, height: 18,
        title: 'Dark Chocolate Chips & Rainbow Sprinkles',
        story: 'Rich dark cocoa, semi-sweet chocolate chips, and shimmering glass jars of holiday sprinkles wait ready for winter baking.',
      },
    ],
    CANNED: [
      {
        id: 'merc_prop_tomatoes',
        label: 'Heirloom Tomatoes',
        left: 35, top: 48, width: 40, height: 15,
        title: 'Ruby Heirloom Tomato Tins',
        story: 'Sun-ripened summer tomatoes—whole, diced, crushed, and simmered into rich sauce—glow bright as stained glass on a snowy afternoon.',
      },
      {
        id: 'merc_prop_pears',
        label: 'Spiced Pear Jar',
        left: 34, top: 76, width: 34, height: 15,
        itemId: 'MERC_PEAR_JAR',
        title: 'Found: Spiced Pear Preserve!',
        story: "A glowing tin of Mabel's clove-spiced orchard pears with a ribbon reading 'Sterling Family Welcome Basket'—tucked right into your Coat Pocket!",
      },
      {
        id: 'merc_prop_broth',
        label: 'Alpine Broth & Soup Tins',
        left: 52, top: 91, width: 44, height: 15,
        title: 'Savory Alpine Broths & Soups',
        story: 'Sturdy vintage chicken, beef, and vegetable broth tins stacked like golden coins along the oak carousel shelf.',
      },
    ],
    SNACKS: [
      {
        id: 'merc_prop_pretzels',
        label: 'Pretzels & Popcorn',
        left: 34, top: 15, width: 34, height: 17,
        title: 'Sourdough Pretzels & Buttered Popcorn',
        story: 'Crisp salted pretzel twists, fluffy cinema popcorn, and kettle chips packed fresh for snowy movie nights.',
      },
      {
        id: 'merc_prop_taffy',
        label: 'Shortbread & Biscuits',
        left: 66, top: 70, width: 34, height: 17,
        itemId: 'MERC_TAFFY_BOX',
        title: 'Found: Winter Taffy Keepsake!',
        story: 'Tucked right behind the butter shortbread and biscuit tins is a festive peppermint-and-maple striped taffy box—you slip it into your Coat Pocket for Zoey and Finn!',
      },
      {
        id: 'merc_prop_biscuits',
        label: 'Roasted Nuts & Trail Mix',
        left: 50, top: 43, width: 38, height: 18,
        title: 'Trail Mix, Pistachios & Granola Bars',
        story: 'Roasted cashews, alpine trail mix, and honey granola bars ideal for a long afternoon on Sledding Hill.',
      },
    ],
    HOUSEHOLD: [
      {
        id: 'merc_prop_lantern',
        label: 'Paper Towels & Tissues',
        left: 56, top: 15, width: 46, height: 18,
        title: 'Quilted Paper Towels & Botanical Tissues',
        story: 'Fluffy rolls of kitchen paper towels and pine-blossom tissue boxes stacked neatly beneath the warm brass lamps.',
      },
      {
        id: 'merc_prop_oil',
        label: 'Brass Gear Oil Can',
        left: 74, top: 34, width: 36, height: 17,
        itemId: 'MERC_GEAR_OIL',
        title: 'Found: Brass Clockwork Oil!',
        story: "Tucked right behind the glowing beeswax jar candles is Jasper's pocket-sized spouted brass oiler! A single drop keeps every clockwork hinge gliding effortlessly.",
      },
      {
        id: 'merc_prop_soap',
        label: 'Scrub Brushes & Linens',
        left: 34, top: 78, width: 44, height: 22,
        title: 'Beechwood Scrub Brushes & Folded Towels',
        story: 'Sturdy wooden scrub brushes in a galvanized pail, folded blue-and-cream linens, and woven storage baskets line the lower shelves.',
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

  function getAisleImageUrl(aisleId) {
    const aisles = (FW.data && FW.data.GROCERY_AISLES) || [];
    const found = aisles.find((a) => a.id === aisleId) || aisles[0];
    if (found && found.image) return found.image;
    const slug = (aisleId || 'CEREAL').toLowerCase();
    return `./public/assets/aistudio/img_mercantile_${slug}.jpg?v=20261214k`;
  }

  // Preload all 6 painted aisle scenes so cylindrical rotations have zero image flash
  let preloadedMercantile = false;
  function preloadMercantileAisleImages() {
    if (preloadedMercantile || typeof Image === 'undefined') return;
    preloadedMercantile = true;
    const aisles = (FW.data && FW.data.GROCERY_AISLES) || [];
    aisles.forEach((a) => {
      if (!a.image) return;
      const img = new Image();
      img.decoding = 'async';
      img.src = a.image;
    });
  }

  function renderPaintedShelfSliceHtml(aisleId, faceClass) {
    const src = getAisleImageUrl(aisleId);
    // Align full 1672x941 scene image pixel-for-pixel inside ARCHWAY_BOX so rest pose matches #scene-img seamlessly
    const wPct = (10000 / ARCHWAY_BOX.width).toFixed(4);
    const hPct = (10000 / ARCHWAY_BOX.height).toFixed(4);
    const lPct = ((-ARCHWAY_BOX.left * 100) / ARCHWAY_BOX.width).toFixed(4);
    const tPct = ((-ARCHWAY_BOX.top * 100) / ARCHWAY_BOX.height).toFixed(4);
    return `
      <div class="merc-shelf-face ${faceClass}" data-shelf-aisle="${aisleId}">
        <img
          class="merc-shelf-photo"
          src="${src}"
          alt=""
          aria-hidden="true"
          draggable="false"
          style="width:${wPct}%;height:${hPct}%;left:${lPct}%;top:${tPct}%"
        />
      </div>
    `;
  }

  function renderShelfPropsHtml(aisleId, state) {
    const props = SHELF_PROPS[aisleId] || [];
    return props
      .map((p) => {
        const isCollectible = !!p.itemId;
        const collected = isCollectible && (state.inventory.includes(p.itemId) || state.usedItems.includes(p.itemId));
        const cls = ['merc-shelf-prop'];
        if (isCollectible && !collected) cls.push('is-treasure');
        if (collected) cls.push('is-collected');
        if (state.showHotspotLabels) cls.push('is-debug');
        return `
          <button
            type="button"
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
  }

  function renderMercantileOverlayHtml(state, spinState) {
    preloadMercantileAisleImages();

    const activeAisle = state.groceryAisle || 'CEREAL';
    const isSpinning = !!spinState?.isSpinning;
    const prevAisle = spinState?.prevAisle || null;
    const dir = spinState?.direction >= 0 ? 'fwd' : 'rev';

    // During spin, animate exiting + entering painted shelf slices inside the oak archway; at rest, show pure painted scene underneath!
    const facesHtml =
      isSpinning && prevAisle && prevAisle !== activeAisle
        ? renderPaintedShelfSliceHtml(prevAisle, `is-exiting dir-${dir}`) +
          renderPaintedShelfSliceHtml(activeAisle, `is-entering dir-${dir}`)
        : '';

    const propsHtml = isSpinning ? '' : renderShelfPropsHtml(activeAisle, state);

    const registerHtml = REGISTER_BUTTONS.map((b) => {
      const active = b.id === activeAisle;
      const debugCls = state.showHotspotLabels ? 'is-debug' : '';
      return `
        <button
          type="button"
          class="merc-register-btn ${active ? 'is-active' : 'is-inactive'} ${debugCls}"
          style="left:${b.left}%;top:${b.top}%;width:${b.width}%;height:${b.height}%;--lamp-left:${b.lampLeft}%"
          data-aisle="${b.id}"
          data-debug-id="register_${b.id.toLowerCase()}"
          data-debug-coords="c:${b.left.toFixed(1)}%,${b.top.toFixed(1)}% ${b.width.toFixed(1)}x${b.height.toFixed(1)}%"
          aria-pressed="${active ? 'true' : 'false'}"
          aria-label="Aisle Control: ${b.label}"
          title="Spin rotating shelf to ${b.label}"
        >
          <span class="merc-register-lamp ${active ? 'is-lit' : 'is-dim'}" aria-hidden="true"></span>
          ${state.showHotspotLabels ? `<span class="merc-register-debug-tag">${b.label}</span>` : ''}
        </button>
      `;
    }).join('');

    return `
      <div class="merc-layer">
        <!-- Central rotating shelf bay aligned strictly inside the oak cabinet frame -->
        <div class="merc-archway-clip">
          <div
            class="merc-archway-box ${isSpinning ? 'is-spinning' : ''}"
            style="left:${ARCHWAY_BOX.left}%;top:${ARCHWAY_BOX.top}%;width:${ARCHWAY_BOX.width}%;height:${ARCHWAY_BOX.height}%"
          >
            ${
              facesHtml
                ? `<div class="merc-drum-stage">${facesHtml}</div>
                   <div class="merc-cylinder-shading" aria-hidden="true"></div>`
                : ''
            }
            <div class="merc-shelf-props-layer">${propsHtml}</div>
            <div class="merc-turntable-arrows ${isSpinning ? 'is-visible' : ''}" aria-hidden="true">
              <span>⟲</span><span>⟳</span>
            </div>
          </div>
        </div>

        <!-- Subtle chalk-shimmer highlight over the native painted "Today's Selection:" sign during spin -->
        <div class="merc-chalkboard-shimmer ${isSpinning ? 'is-updating' : ''}" aria-hidden="true"></div>

        <!-- Full-row clickable brass Aisle Control cash register buttons over the native glowing amber lamps -->
        <div class="merc-register-layer">
          ${registerHtml}
        </div>
      </div>
    `;
  }

  Object.assign(FW, {
    MERC_ARCHWAY_BOX: ARCHWAY_BOX,
    MERC_REGISTER_BUTTONS: REGISTER_BUTTONS,
    MERC_SHELF_PROPS: SHELF_PROPS,
    getAisleImageUrl,
    preloadMercantileAisleImages,
    getShelfPropById,
    renderMercantileOverlayHtml,
  });
})(window);
