(function (global) {
  const FW = (global.FaradayWeb = global.FaradayWeb || {});
  const IMG_BASE = global.FARADAY_IMG_BASE || './public/assets/aistudio';
  const IMG_FALLBACK_BASE = global.FARADAY_IMG_FALLBACK_BASE || './app/src/main/res/drawable-nodpi';
  const imgPath = (filename) => `${IMG_BASE}/${filename}`;

  const ITEMS = {
    SMART_HOUSE_MANUAL: {
      id: 'SMART_HOUSE_MANUAL',
      name: 'Tattered Lab Notebook',
      shortName: 'House Manual',
      emoji: '📜',
      description:
        "A tattered working lab notebook found on the living room coffee table—crammed with erratic equations, doodles, crossed-out math, arrows, and buried household clues.",
      clueText:
        'Benevolent Overlord Safe Reset:\n1. Mudroom Wash\n2. Instant Hearth\n3. Stealth TV\n4. Rotating Pantry\n(Never flip the unlabeled brass switch!)',
    },
    BRASS_OVERRIDE_KEY: {
      id: 'BRASS_OVERRIDE_KEY',
      name: 'Brass Override Key',
      shortName: 'Brass Key',
      image: imgPath('img_item_brass_key.png'),
      emoji: '🗝️',
      description:
        "A gleaming vintage brass key riding on the impossibly deep rotating pantry carousel! Unlocks the dining nook's hidden mechanical control panel.",
    },
    CRYSTALLIZED_HONEY: {
      id: 'CRYSTALLIZED_HONEY',
      name: 'Crystallized Honey',
      shortName: 'Honey Jar',
      image: imgPath('img_item_honey_jar.png'),
      emoji: '🍯',
      description:
        'Who puts honey in the fridge?! Still, a warm dab of sweet honey is just the thing to perk up a shivering pocket-sized puffball.',
    },
    LAB_NOTEBOOK: {
      id: 'LAB_NOTEBOOK',
      name: 'Quantum Menu & Lab Note',
      shortName: 'Oven Clue',
      emoji: '📋',
      description:
        "Tilly's chalkboard recipe note scribbled alongside Frank's brass-dial sketch for the opinionated steampunk oven.",
      clueText:
        'Oven Calibration Order:\n1. Snowflake (Snowbank Rescue)\n2. Candy Cane (Sparkling Lemonade)\n3. Cinnamon Swirl (Mini Pastries)\n4. Golden Star (Quantum Harmony)',
    },
    CONDUCTOR_KEY: {
      id: 'CONDUCTOR_KEY',
      name: "Walt's Conductor Key",
      shortName: 'Train Key',
      image: imgPath('img_item_conductor_key.png'),
      emoji: '🔑',
      description:
        "A gleaming brass key tucked in the caboose of Walt Bellwether's painted steam locomotive. Unlocks the Gravy Train chime switchboard!",
    },
    TRAIN_SCHEDULE: {
      id: 'TRAIN_SCHEDULE',
      name: "Sylvie's Route Schedule",
      shortName: 'Route Clue',
      emoji: '🎵',
      description:
        "A flour-dusted route card tucked by the Ireland castle diorama showing the exact 4-bell dispatch order so Walt's trains never collide!",
      clueText:
        'Gravy Train 4-Chime Sequence:\n1st: Tuscan Red\n2nd: Dessert Gold\n3rd: Irish Pine\n4th: Frost Blue',
    },
    COPPER_LEAD: {
      id: 'COPPER_LEAD',
      name: 'Copper Coupling Lead',
      shortName: 'Copper Lead',
      image: imgPath('img_item_copper_lead.png'),
      emoji: '⚡',
      description:
        "A gleaming hand-wound copper lab lead (with a suspiciously helpful hint of chocolate pudding luck!) for Finn's secret basement bedrock panel.",
    },
    RIDGE_CRYSTAL: {
      id: 'RIDGE_CRYSTAL',
      name: 'Battery Bedrock Crystal',
      shortName: 'Glow Stone',
      image: imgPath('img_item_ridge_crystal.png'),
      emoji: '💎',
      description:
        "A pale translucent crystal from the glowing subterranean vein beneath the Sterling house—just like Tom's ridge rock that lights up whenever Fluff hops near!",
    },
    MINERAL_CHARM: {
      id: 'MINERAL_CHARM',
      name: "Tom's Two-Rock Charm",
      shortName: 'Salve Charm',
      image: imgPath('img_item_mineral_charm.png'),
      emoji: '🎀',
      description:
        "A festive crimson-ribboned charm from Tom's Apothecary & Mabel's General Store, blending Faraday Falls' two-rock herbal wonder with holiday cheer.",
    },
    MERC_BOXTOP_TOKEN: {
      id: 'MERC_BOXTOP_TOKEN',
      name: 'Golden Cereal Box-Top',
      shortName: 'Box-Top',
      emoji: '🥣',
      description:
        "A gleaming 1954 Starry Cornflakes prize token tucked behind Mabel's oat canisters, stamped with a tiny brass gear emblem.",
      clueText:
        "Mabel's Rotating Aisle Ledger:\n• Cereal — Top Prize Box-Top\n• Dry Goods — Jasper's Pantry Tag\n• Baking — Madagascar Vanilla\n• Canned — Spiced Pear Preserve\n• Snacks — Taffy Keepsake\n• Household — Brass Gear Oil",
    },
    MERC_PANTRY_TAG: {
      id: 'MERC_PANTRY_TAG',
      name: "Jasper's Pantry Gear Tag",
      shortName: 'Gear Tag',
      emoji: '🏷️',
      description:
        "A stamped copper tag tucked beside the apothecary lentil jars noting the exact gear ratio for Faraday Falls' famous rotating grocery drum.",
      clueText:
        "Jasper's Clockwork Calibration Note:\n\"Every 60° turn brings a fresh pantry sector forward—keep the top brass pinion oiled and the turntable hums like a pocket watch!\"",
    },
    MERC_VANILLA_VIAL: {
      id: 'MERC_VANILLA_VIAL',
      name: 'Alpine Vanilla Extract',
      shortName: 'Vanilla',
      emoji: '🧴',
      description:
        "A dark amber apothecary bottle of Tilly's favorite winter vanilla bean extract—smells like fresh snowfall and cinnamon pastry!",
    },
    MERC_PEAR_JAR: {
      id: 'MERC_PEAR_JAR',
      name: 'Spiced Pear Preserve',
      shortName: 'Spiced Pears',
      emoji: '🍐',
      description:
        "A sealed glass jar of golden orchard pears simmered with clove and star anise—labeled 'Reserve for Sterling Family Welcome Basket!'",
    },
    MERC_TAFFY_BOX: {
      id: 'MERC_TAFFY_BOX',
      name: 'Winter Taffy Keepsake',
      shortName: 'Taffy Box',
      emoji: '🍬',
      description:
        "A striped peppermint-and-maple taffy tin hidden behind the pretzel barrel—Zoey and Finn would definitely call this 'critical fuel for science.'",
    },
    MERC_GEAR_OIL: {
      id: 'MERC_GEAR_OIL',
      name: 'Brass Clockwork Oil',
      shortName: 'Gear Oil',
      emoji: '🛢️',
      description:
        "A miniature spouted brass oiler from the Household shelf—keeps lanterns, hinges, and overhead mercantile gears turning without a squeak!",
    },
  };

  const MUDROOM_ZONES = {
    CUBBY_BASKETS: { id: 'CUBBY_BASKETS', label: 'Upper Cubby Baskets' },
    COAT_HOOKS: { id: 'COAT_HOOKS', label: 'Brass Coat Hooks' },
    FLOOR_TILES: { id: 'FLOOR_TILES', label: 'Tiled Floor Sensors' },
  };

  const MUDROOM_ITEMS = [
    { id: 'FALLEN_PARKA', name: 'Fallen Parka', shortName: 'Parka', targetZone: 'COAT_HOOKS', image: imgPath('img_item_fallen_parka.png'), normX: 0.19, normY: 0.68, w: 0.11, h: 0.14 },
    { id: 'PUFFER_COAT', name: 'Striped Puffer', shortName: 'Puffer', targetZone: 'COAT_HOOKS', image: imgPath('img_item_puffer_coat.png'), normX: 0.67, normY: 0.66, w: 0.10, h: 0.13 },
    { id: 'KNIT_MITTENS', name: 'Knit Mittens', shortName: 'Mittens', targetZone: 'CUBBY_BASKETS', image: imgPath('img_item_knit_mittens.png'), normX: 0.36, normY: 0.66, w: 0.10, h: 0.11 },
    { id: 'PLAID_SCARF', name: 'Beanie & Scarf', shortName: 'Scarf', targetZone: 'CUBBY_BASKETS', image: imgPath('img_item_plaid_scarf.png'), normX: 0.51, normY: 0.66, w: 0.11, h: 0.11 },
    { id: 'SNOW_BOOTS', name: 'Snow Boots', shortName: 'Boots', targetZone: 'FLOOR_TILES', image: imgPath('img_item_snow_boots.png'), normX: 0.36, normY: 0.88, w: 0.11, h: 0.12 },
    { id: 'WET_SNEAKERS', name: 'Muddy Sneakers', shortName: 'Shoes', targetZone: 'FLOOR_TILES', image: imgPath('img_item_wet_sneakers.png'), normX: 0.65, normY: 0.89, w: 0.11, h: 0.12 },
  ];

  const GROCERY_AISLES = [
    { id: 'CEREAL', label: 'Cereal', image: imgPath('img_mercantile_cereal.jpg') + '?v=20261214k', summary: 'Corn Flakes, Honey O’s, Cheerios, and alpine granola spin into reach!' },
    { id: 'DRY_GOODS', label: 'Dry Goods', image: imgPath('img_mercantile_dry_goods.jpg') + '?v=20261214k', summary: 'Glass apothecary jars of rice, beans, lentils, pasta, and maple syrup glide forward!' },
    { id: 'BAKING', label: 'Baking', image: imgPath('img_mercantile_baking.jpg') + '?v=20261214k', summary: 'All-purpose flour, cocoa, chocolate chips, sprinkles, and vanilla extract rotate into view!' },
    { id: 'CANNED', label: 'Canned', image: imgPath('img_mercantile_canned.jpg') + '?v=20261214k', summary: 'Heirloom tomatoes, spiced pears, soup tins, and savory broths lock into place!' },
    { id: 'SNACKS', label: 'Snacks', image: imgPath('img_mercantile_snacks.jpg') + '?v=20261214k', summary: 'Pretzels, popcorn, roasted nuts, granola bars, and shortbread cookies roll around!' },
    { id: 'HOUSEHOLD', label: 'Household', image: imgPath('img_mercantile_household.jpg') + '?v=20261214k', summary: 'Paper towels, fragrant soaps, beeswax candles, cleaners, and scrub brushes slide right up!' },
  ];

  const CHOICES = {
    SMART_HOUSE_SCIENCE: {
      id: 'SMART_HOUSE_SCIENCE',
      speakerName: 'Zoey & Finn',
      speakerRole: 'NASA-Grade House Testers',
      prompt: 'Zoey bounces on the sectional, deploys the Stealth TV, and grins. "Don\'t worry, Mom! I\'ll test every switch and button. Can I keep investigating? For science?"',
      options: [
        { id: 'for_science', label: '"For science!" (Explore Boldly)', subtitle: "Cheer on Zoey and Finn's fearless curiosity!", reaction: '"YES!" Zoey cheers. "Check the endless rotating pantry on the left for a brass key so we can get our dinner back!"', cheerTag: 'For Science!', finaleSnippet: "Zoey and Finn laughed about conquering The Benevolent Overlord on day one 'for science!'" },
        { id: 'lab_protocol', label: '"Check the Lab Notebook First!"', subtitle: 'Run a careful, peer-reviewed household experiment with Finn', reaction: 'Finn salutes with the tattered lab notebook! "Smart call, Dr. Sterling—check the rotating pantry for the brass key!"', cheerTag: 'Lab Protocol', finaleSnippet: "Lyra's careful lab notebook notes finally tamed every quirky button inside The Benevolent Overlord" },
      ],
    },
    KIDS_WING_EXPLORE: {
      id: 'KIDS_WING_EXPLORE',
      speakerName: 'Zoey Sterling',
      speakerRole: 'Chief Lab Officer of Upstairs Wing',
      prompt: 'Zoey grins beneath shimmering Aurora lights. "Mom! Real borosilicate flasks AND a 25-foot secret crawl tunnel! What should we test first?"',
      options: [
        { id: 'crawl_tunnel', label: "Crawl the Secret Tunnel to Ayla's Stars", subtitle: "Commute on hands and knees to Ayla's starry planetarium ('Tars!')", reaction: "Halfway through the softly lit tunnel, Ayla points straight up at Orion and whispers, 'Tars...'", cheerTag: 'Starlight Explorer', finaleSnippet: 'Zoey and Ayla giggled in their starry observatory and rope-suspended Aurora lair' },
        { id: 'bubble_bathroom', label: 'Test Page 22: The Bubble Bathroom!', subtitle: "Flip Finn's kid-safe brass toggle for dry-touch vanilla rainbow bubbles", reaction: "BLOOP-BLOOP! Iridescent dry-touch bubbles cascade floor-to-ceiling! 'Can we take a bath every morning?!'", cheerTag: 'Bubble Nobel Prize', finaleSnippet: "rainbow dry-touch soap bubbles drifted cheerfully out of the girls' famous bubble bathroom" },
      ],
    },
    RISING_SPOON_BAKE: {
      id: 'RISING_SPOON_BAKE',
      speakerName: 'Tilly',
      speakerRole: 'Owner of The Rising Spoon',
      prompt: '"Oh, look at those sparkling sapphire eyes peeking out of your pocket! My opinionated oven has been acting moody. What shall we let him bake?"',
      options: [
        { id: 'cinnamon_pastries', label: 'Cinnamon-Cherry Mini Pastries', subtitle: 'Golden swirls that make Fluff purr', reaction: '"Head Chef Fluff approves! Check my giant Quantum Chalkboard Menu behind the counter to calibrate the oven\'s 4 brass dials!"', cheerTag: 'Cozy Purr', finaleSnippet: "Tilly passed out warm trays of Fluff's favorite cinnamon-cherry mini pastries" },
        { id: 'quantum_pizzas', label: 'Oven-Vetoed Pepperoni & Cheese Pizzas', subtitle: 'Piping-hot slices with sparkling lemonade', reaction: '"Ha! Never argue with a sentient brick oven when the girls are hungry! Peek at the Quantum Chalkboard to calibrate the dials!"', cheerTag: 'Oven Approved', finaleSnippet: "Tilly's opinionated oven triumphantly served bubbling holiday pizzas and sparkling lemonade" },
      ],
    },
    GRAVY_TRAIN_TEST: {
      id: 'GRAVY_TRAIN_TEST',
      speakerName: 'Walt & Sylvie Bellwether',
      speakerRole: 'Conductors of Whistle-Stop World Kitchen',
      prompt: '"Welcome back aboard, eccentric misfits!" Sylvie laughs softly. "How should we test whether happy Fluff steadies our kitchen and tracks?"',
      options: [
        { id: 'purr_lasagna', label: "Sylvie's Purr-Baked Lasagna Test", subtitle: "Let Sylvie rub Fluff's belly right beside the kitchen ovens", reaction: '"Mon dieu—he purred and the lasagna baked three minutes early! Grab Walt\'s Conductor Key on the México locomotive!"', cheerTag: 'Purr-Baked Magic', finaleSnippet: "Sylvie unveiled a bubbling feast of purr-baked holiday lasagna while Walt's trains chimed in harmony" },
        { id: 'dessert_world', label: 'Dessert World Chocolate Mountain Lap', subtitle: 'Let Zoey, Ayla, and Fluff sample vanilla cream & churros', reaction: '"Look at Fluff licking vanilla cream—the candy-lit carnival track brightened right up! Check the México locomotive for Walt\'s key!"', cheerTag: 'Dessert Express', finaleSnippet: 'the Bellwether Express looped merrily through Dessert World with churros and a chocolate fountain' },
      ],
    },
    APOTHECARY_REMEDY: {
      id: 'APOTHECARY_REMEDY',
      speakerName: 'Tom',
      speakerRole: 'Herbalist, Chemist & Rock Collector',
      prompt: 'Tom sets down his stoneware jar of two-rock salve as Fluff peeks out. "Well, hello there! What brings a biologist and a sparkling puffball to my apothecary?"',
      options: [
        { id: 'biologist_notes', label: "Share Lyra's Biologist Field Notes", subtitle: 'Discuss thermoregulation, honey metabolism, and mineral resonance', reaction: "Tom chuckles warmly. 'Half the town talks like that before breakfast! Check my glowing crystal cabinet on the right!'", cheerTag: 'Field Biologist', finaleSnippet: 'Lyra and Tom swapped chemistry stories beside his greenhouse apothecary and mineral cabinet' },
        { id: 'fly_me_moon', label: 'Ask About His Two-Rock Salve Discovery', subtitle: "Hear the hilarious 'Fly Me to the Moon' story!", reaction: "Tom laughs! 'Three weeks of humming Fly Me to the Moon before I realized it was rock dust from two minerals!'", cheerTag: 'Two-Rock Chemist', finaleSnippet: "Tom laughed about lucky socks and 'Fly Me to the Moon' while mixing jars of his legendary mineral salve" },
      ],
    },
    THINK_TANK_SECRET: {
      id: 'THINK_TANK_SECRET',
      speakerName: 'Finn Sterling',
      speakerRole: 'Think Tank Physicist & Dad',
      prompt: '"Whoa—Fluff isn\'t a battery, he\'s resonating with the Battery Bedrock itself!" Finn grins. "What\'s our official scientific plan for tomorrow?"',
      options: [
        { id: 'misfits_secret', label: 'Keep Fluff Safe with the Eccentric Misfits', subtitle: "Go at Fluff's pace with Tilly, Sylvie, and Tom!", reaction: '"You\'re right, Dr. Sterling! Connect the Copper Lead to the switchboard and let\'s steady the house lights!"', cheerTag: 'Gentle Biology', finaleSnippet: "Lyra, Finn, Tilly, Sylvie, and Tom raised mugs to their secret 'Eccentric Misfits' pact" },
        { id: 'pudding_physics', label: 'Quiet Resonance Notes + Chocolate Pudding!', subtitle: 'Share calm coupling insights without exposing Fluff', reaction: '"Ha! Chocolate pudding logged right beside calm resonance! Pop the Copper Lead onto the brass panel!"', cheerTag: 'Pudding Physics', finaleSnippet: 'Finn grinned over his Think Tank badge as calm resonance kept the valley lights humming' },
      ],
    },
    MAIN_STREET_TOAST: {
      id: 'MAIN_STREET_TOAST',
      speakerName: 'Mabel, Jasper & Tom',
      speakerRole: 'Faraday Falls Neighbors',
      prompt: '"Look at Zoey chatting with Rose and Lily, and Ayla clapping at the stars!" Mabel smiles. "Lyra, give us your official Faraday Falls holiday toast!"',
      options: [
        { id: 'science_magic', label: '"To Science Waiting to Be Explained!"', subtitle: 'Celebrating lateral thinkers, bubble bathrooms, and glowing fluffballs', reaction: '"Hear, hear!" Tom beams. "Place your Glow Stone and Two-Rock Charm on the Grand Tree to align the starlight rings!"', cheerTag: 'Curious Hearts', finaleSnippet: 'everyone lifted steaming cocoa mugs to Lyra\'s bright toast: "To Science Waiting to Be Explained!"' },
        { id: 'eccentric_misfits', label: '"To Eccentric Misfits & Found Family!"', subtitle: "Celebrating Tilly's window booth, Miss Winnie's hugs, and home at last", reaction: '"Welcome home, Sterlings!" Mabel cheers. "Place the Glow Stone and Two-Rock Charm on the Grand Tree!"', cheerTag: 'Found Family', finaleSnippet: 'the whole square echoed Lyra\'s heartwarming toast: "To Eccentric Misfits & Found Family!"' },
      ],
    },
  };

  const WORLD_PINS = [
    { id: 'pin_main_street', title: 'Downtown Main Street', subtitle: 'Holiday Tree Plaza', roomId: 'MAIN_STREET', normX: 0.34, normY: 0.66, accent: '#E57373' },
    { id: 'pin_rising_spoon', title: 'The Rising Spoon', subtitle: "Tilly's Steampunk Bakery", roomId: 'RISING_SPOON', normX: 0.405, normY: 0.61, accent: '#FFB74D' },
    { id: 'pin_apothecary', title: 'Apothecary', subtitle: 'The Pebble & Pestle', roomId: 'APOTHECARY', normX: 0.085, normY: 0.81, accent: '#81C784' },
    { id: 'pin_mercantile', title: 'General Grocery', subtitle: 'Clockwork Mercantile', roomId: 'CLOCKWORK_MERCANTILE', normX: 0.215, normY: 0.70, accent: '#D4A74F' },
    { id: 'pin_whistle_stop', title: 'Whistle-Stop Kitchen', subtitle: 'Toy-Train Restaurant', roomId: 'GRAVY_TRAIN', normX: 0.285, normY: 0.56, accent: '#D96B43' },
    { id: 'pin_sterling_house', title: 'Sterling Smart House', subtitle: 'Mudroom, Kitchen & Hearth', roomId: 'EXTERIOR', normX: 0.875, normY: 0.42, accent: '#5FA8D3' },
    { id: 'pin_kids_wing', title: "Upstairs Kids' Wing", subtitle: 'Aurora, Stars & Bath', roomId: 'KIDS_WING', normX: 0.865, normY: 0.34, accent: '#5AE4A7' },
    { id: 'pin_master_suite', title: 'Master Suite', subtitle: 'Canopy Bed & Copper Tub', roomId: 'MASTER_SUITE', normX: 0.725, normY: 0.43, accent: '#E6A756' },
    { id: 'pin_little_sprouts', title: 'Little Sprouts Depot', subtitle: 'Tree-Canopy Daycare', roomId: 'LITTLE_SPROUTS_DEPOT', normX: 0.24, normY: 0.44, accent: '#9CCC65' },
    { id: 'pin_faraday_academy', title: 'Faraday Academy', subtitle: 'Main Hall & Moon Lab', roomId: 'FARADAY_ACADEMY', normX: 0.145, normY: 0.42, accent: '#B388FF' },
    { id: 'pin_sledding_hill', title: 'Sledding Hill', subtitle: 'Vintage Sled & Snowman', roomId: 'SLEDDING_HILL', normX: 0.88, normY: 0.55, accent: '#81D4FA' },
    { id: 'pin_secret_lab', title: 'Sterling Rock Lab', subtitle: 'Battery Bedrock Vein', roomId: 'SECRET_LAB', normX: 0.715, normY: 0.62, accent: '#42C5FF' },
  ];

  const WORLD_DISCOVERIES = [
    { id: 'disc_waterfall', title: 'Faraday Falls & Skating Pond', badge: 'Upper Bend', description: 'Glistening winter water plunges down icy basalt cliffs into the frozen Skating Pond—while deep below hums the Battery Bedrock vein!', normX: 0.51, normY: 0.47 },
    { id: 'disc_think_tank', title: 'The Think Tank & Observatory', badge: 'Mountain Crest', description: "Crowning the snowy mountain crest stands the glowing Think Tank & Observatory where Finn lands his mysterious 'thinking' job!", normX: 0.785, normY: 0.175 },
    { id: 'disc_clinic', title: "Dr. Arthur's Clinic Cottage", badge: 'Riverside Road', description: "Smelling of gingerbread cookies and winter pine, here Dr. Arthur patched up Zoey's forehead after she met the rogue ceiling ladder!", normX: 0.855, normY: 0.74 },
  ];

  const ROOMS = {
    EXTERIOR: {
      id: 'EXTERIOR', title: 'Sterling Smart House', subtitle: 'Heated Driveway & Twin-Turret Arrival',
      image: imgPath('img_scene_01_house_exterior.jpg'), aspect: 1448 / 1086, naturalW: 1448, naturalH: 1086, effectId: 'OUTDOOR_SNOW',
      introStory: 'Your car rolls onto the steaming heated driveway! Light-blue siding, twin turrets, and a snowy waterfall welcome the Sterlings to Faraday Falls. Tap the front porch to step closer!',
      nextRoomId: 'PORCH', exitLabel: 'Step onto Front Porch',
      hotspots: [{ id: 'exterior_front_porch', label: 'Front Porch & Door', x: 0.445, y: 0.635, w: 0.20, h: 0.25, kind: 'TRANSITION', target: 'PORCH' }],
    },
    PORCH: {
      id: 'PORCH', title: 'Front Porch', subtitle: 'Open Doorway to The Benevolent Overlord',
      image: imgPath('img_scene_02_porch_open_door.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'OUTDOOR_SNOW',
      introStory: 'Warm string lights glow overhead and the stained-glass front door stands invitingly open into the mudless mudroom. Tap the open doorway to step inside!',
      nextRoomId: 'MUDROOM', exitLabel: 'Enter the Mudroom',
      hotspots: [{ id: 'porch_open_doorway', label: 'Open Doorway Inside', x: 0.53, y: 0.50, w: 0.23, h: 0.68, kind: 'TRANSITION', target: 'MUDROOM' }],
    },
    MUDROOM: {
      id: 'MUDROOM', title: 'The Mudless Mudroom', subtitle: 'Pick Up & Sort All 6 Winter Items!',
      image: imgPath('img_scene_04_mudroom_clean.jpg'), aspect: 1536 / 1024, naturalW: 1536, naturalH: 1024, effectId: 'MUDROOM', puzzleType: 'MUDROOM_SYSTEM',
      introStory: 'Tap the 6 scattered winter items to pick them up, then select each from your tray and tap the Coat Hooks, Upper Cubbies, or Floor Tiles BEFORE pressing the left wall Smart Panel!',
      nextRoomId: 'SMART_HOUSE', exitLabel: 'Enter Smart House',
      hotspots: [
        { id: 'mudroom_zone_cubbies', label: 'Cubbies (Mittens/Scarf)', x: 0.50, y: 0.23, w: 0.44, h: 0.14, kind: 'MUDROOM_DROP', zone: 'CUBBY_BASKETS' },
        { id: 'mudroom_zone_hooks', label: 'Brass Coat Hooks', x: 0.50, y: 0.45, w: 0.44, h: 0.22, kind: 'MUDROOM_DROP', zone: 'COAT_HOOKS' },
        { id: 'mudroom_zone_floor', label: 'Tiled Floor Sensors', x: 0.51, y: 0.89, w: 0.42, h: 0.18, kind: 'MUDROOM_DROP', zone: 'FLOOR_TILES' },
        { id: 'mudroom_system_button', label: 'SYSTEM START Panel', x: 0.10, y: 0.44, w: 0.12, h: 0.20, kind: 'MUDROOM_SYSTEM' },
        { id: 'mudroom_interior_door', label: 'Door to Living Room', x: 0.93, y: 0.55, w: 0.14, h: 0.72, kind: 'MUDROOM_EXIT' },
      ],
    },
    SMART_HOUSE: {
      id: 'SMART_HOUSE', title: 'Sterling Smart House', subtitle: 'Great Room, Kitchen Pantry & Stone Hearth',
      image: imgPath('img_room_smart_house_great_room.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941,
      subViews: {
        GREAT_ROOM: { label: 'Dining & Great Room', image: imgPath('img_room_smart_house_great_room.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'NONE' },
        KITCHEN_PANTRY: { label: 'Kitchen & Pantry', image: imgPath('img_room_smart_house_kitchen_pantry.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'KITCHEN' },
        LIVING_HEARTH: { label: 'Living Room', image: imgPath('img_room_smart_house_living_hearth.jpg'), aspect: 1448 / 1086, naturalW: 1448, naturalH: 1086, effectId: 'LIVING_ROOM' },
        UPSTAIRS_HALLWAY: { label: 'Upstairs Hallway', image: imgPath('img_room_smart_house_living_hearth.jpg'), aspect: 1448 / 1086, naturalW: 1448, naturalH: 1086, effectId: 'LIVING_ROOM' },
      },
      puzzleType: 'SMART_HOUSE_PANEL',
      introStory: 'Switch views above between Great Room, Kitchen & Pantry, and Fireplace Lounge! Grab the Lab Notebook on the island, open the tall pantry for the Brass Override Key, and calm the dining table!',
      nextRoomId: 'RISING_SPOON', exitLabel: 'Visit The Rising Spoon',
      hotspots: [
        // GREAT_ROOM
        { id: 'house_mudroom_panel', subView: 'GREAT_ROOM', label: 'Kitchen Island Smart Panel', x: 0.21, y: 0.78, w: 0.14, h: 0.20, kind: 'FIND_ITEM', itemId: 'SMART_HOUSE_MANUAL', title: 'Found: Tattered Lab Notebook!', story: "Tucked beside the glowing droplet smart-home panel on the kitchen island sits the nervous realtor's Tattered Lab Notebook with the 4-step Smart-House reset order!" },
        { id: 'house_dining_table', subView: 'GREAT_ROOM', label: 'The Table That Ate Dinner', x: 0.55, y: 0.66, w: 0.22, h: 0.22, kind: 'PUZZLE', puzzleType: 'SMART_HOUSE_PANEL', requiredItems: ['BRASS_OVERRIDE_KEY'], missingPrompt: 'Whir-CLICK! The dining table swallowed the dinner plates straight down into its pedestal! Open the tall wooden pantry door in the Kitchen & Pantry view to find the Brass Override Key.', solvedMessage: "WHIRRR-DING! The tabletop glides open to return the dishes and the house lights steady—time to visit Tilly's Rising Spoon!" },
        { id: 'house_sectional_couch', subView: 'GREAT_ROOM', label: 'Plush Leather Sectional', x: 0.87, y: 0.76, w: 0.22, h: 0.30, kind: 'CHOICE', choiceId: 'SMART_HOUSE_SCIENCE' },
        // KITCHEN_PANTRY
        { id: 'house_rotating_pantry', subView: 'KITCHEN_PANTRY', label: 'Tall Rotating Pantry', x: 0.17, y: 0.56, w: 0.14, h: 0.44, kind: 'SMART_PANTRY' },
        { id: 'house_kitchen_island_panel', subView: 'KITCHEN_PANTRY', label: 'Island Smart Droplet Panel', x: 0.395, y: 0.79, w: 0.10, h: 0.14, kind: 'FIND_ITEM', itemId: 'SMART_HOUSE_MANUAL', title: 'Found: Tattered Lab Notebook!', story: "Tucked beside the glowing blue droplet panel on the kitchen island sits the realtor's Tattered Lab Notebook with the safe Smart-House reset order!" },
        { id: 'house_kitchen_window_sink', subView: 'KITCHEN_PANTRY', label: 'Kitchen Window & Faucet', x: 0.735, y: 0.56, w: 0.14, h: 0.22, kind: 'LORE', title: 'Refreshingly Ordinary Faucet', story: 'Through the multipaned kitchen window, snow blankets the pine trees—and twisting the brass faucet yields plain, clear mountain water with zero surprises!' },
        // LIVING_HEARTH
        { id: 'house_fireplace_button', subView: 'LIVING_HEARTH', label: 'Fireplace Push-Button', x: 0.382, y: 0.585, w: 0.09, h: 0.14, kind: 'SMART_FIREPLACE_BTN' },
        { id: 'house_stone_fireplace', subView: 'LIVING_HEARTH', label: 'Instant Stone Hearth', x: 0.58, y: 0.63, w: 0.18, h: 0.20, kind: 'SMART_FIREPLACE_INSPECT' },
        { id: 'house_unlabeled_switch', subView: 'LIVING_HEARTH', label: 'Upstairs Loft Brass Switch', x: 0.585, y: 0.33, w: 0.16, h: 0.14, kind: 'LORE', title: 'Rogue Ceiling Ladder!', story: "CLATTER! A heavy vintage wooden ladder drops out of the upstairs ceiling hatch! 'The house hit me!' Zoey squeaks—thank goodness Dr. Arthur's clinic is just fifteen minutes away." },
        { id: 'house_living_couch', subView: 'LIVING_HEARTH', label: 'Living Room Sectional', x: 0.25, y: 0.80, w: 0.34, h: 0.18, kind: 'CHOICE', choiceId: 'SMART_HOUSE_SCIENCE' },
      ],
    },
    KIDS_WING: {
      id: 'KIDS_WING', title: "Upstairs Kids' Wing", subtitle: 'Aurora Lab, Starry Nest & Ocean Bubble Bath',
      image: imgPath('img_room_kids_ayla_aurora.jpg'), aspect: 1670 / 942, naturalW: 1670, naturalH: 942,
      subViews: {
        AURORA_LAB: { label: 'Aurora Lab', image: imgPath('img_room_kids_ayla_aurora.jpg'), aspect: 1670 / 942, naturalW: 1670, naturalH: 942, effectId: 'NONE' },
        STARRY_NEST: { label: 'Starry Nest', image: imgPath('img_room_kids_zoey_stars.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'NONE' },
        OCEAN_BATHROOM: { label: 'Ocean Bath', image: imgPath('img_room_kids_ocean_bath.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'BATHROOM' },
      },
      introStory: 'Shimmering Aurora lights dance above glowing marine flasks, a 25-foot crawl tunnel connects to the Starry Nest, and the bioluminescent Ocean Bathroom bursts with rainbow bubbles!',
      nextRoomId: 'RISING_SPOON', exitLabel: 'Visit The Rising Spoon',
      hotspots: [
        // AURORA_LAB
        { id: 'kids_aurora_bed', subView: 'AURORA_LAB', label: 'Aurora Ceiling & Bed', x: 0.20, y: 0.64, w: 0.30, h: 0.36, kind: 'KIDS_AURORA' },
        { id: 'kids_lab_bench', subView: 'AURORA_LAB', label: 'Marine Science Bench', x: 0.72, y: 0.56, w: 0.26, h: 0.28, kind: 'CHOICE', choiceId: 'KIDS_WING_EXPLORE' },
        { id: 'kids_secret_tunnel', subView: 'AURORA_LAB', label: '25-Foot Secret Tunnel', x: 0.935, y: 0.71, w: 0.13, h: 0.36, kind: 'KIDS_TUNNEL' },
        { id: 'kids_aurora_window_seat', subView: 'AURORA_LAB', label: 'Snowy Dormer Window Seat', x: 0.495, y: 0.52, w: 0.16, h: 0.32, kind: 'KIDS_BUBBLES' },
        // STARRY_NEST
        { id: 'kids_starry_tunnel', subView: 'STARRY_NEST', label: 'Secret Tunnel to Aurora Lab', x: 0.075, y: 0.71, w: 0.14, h: 0.36, kind: 'KIDS_TUNNEL' },
        { id: 'kids_starry_dome', subView: 'STARRY_NEST', label: 'Constellation Planetarium Dome', x: 0.48, y: 0.18, w: 0.62, h: 0.24, kind: 'LORE', title: "Ayla's Starry Constellation Dome", story: "Twinkling fiber-optic constellations trace Orion, Cassiopeia, and the Milky Way across the curved ceiling—Ayla points straight up and beams, 'Tars!'" },
        { id: 'kids_starry_nest_bed', subView: 'STARRY_NEST', label: 'Cozy Round Starry Nest Bed', x: 0.49, y: 0.78, w: 0.40, h: 0.28, kind: 'CHOICE', choiceId: 'KIDS_WING_EXPLORE' },
        // OCEAN_BATHROOM
        { id: 'kids_bubble_bathroom', subView: 'OCEAN_BATHROOM', label: 'Coral Bubble Tub & Shower', x: 0.435, y: 0.56, w: 0.27, h: 0.44, kind: 'KIDS_BUBBLES' },
        { id: 'kids_bath_panel', subView: 'OCEAN_BATHROOM', label: 'Smart Bubble Control Panel', x: 0.735, y: 0.50, w: 0.08, h: 0.13, kind: 'KIDS_BUBBLES' },
        { id: 'kids_bath_to_aurora', subView: 'OCEAN_BATHROOM', label: 'Archway to Aurora Lab', x: 0.05, y: 0.56, w: 0.10, h: 0.56, kind: 'KIDS_AURORA' },
        { id: 'kids_bath_to_stars', subView: 'OCEAN_BATHROOM', label: 'Archway to Starry Nest', x: 0.95, y: 0.56, w: 0.10, h: 0.56, kind: 'KIDS_TUNNEL' },
      ],
    },
    MASTER_SUITE: {
      id: 'MASTER_SUITE', title: "Lyra & Finn's Master Suite", subtitle: 'Living-Branch Canopy, Hearth & Copper Tub',
      image: imgPath('img_room_master_suite.jpg'), aspect: 1671 / 941, naturalW: 1671, naturalH: 941, effectId: 'NONE',
      introStory: 'Carved living tree branches arch over a forest-green canopy bed, scarlet cardinals perch outside the grand sunset window, and a copper soaking tub glows through the stone arch.',
      nextRoomId: 'RISING_SPOON', exitLabel: 'Visit The Rising Spoon',
      hotspots: [
        { id: 'master_bed', label: 'Forest-Canopy Bed', x: 0.21, y: 0.62, w: 0.32, h: 0.46, kind: 'LORE', title: 'Living-Branch Canopy Bed', story: 'Twisted timber pillars carved like mountain pines hold draped linen curtains above a deep emerald quilt.' },
        { id: 'master_window', label: 'Arched Sunset Window', x: 0.49, y: 0.38, w: 0.28, h: 0.46, kind: 'LORE', title: 'Faraday Valley Sunset & Cardinals', story: 'Through towering cathedral panes, scarlet cardinals watch the alpine lake glow gold and violet beneath snow-crowned peaks.' },
        { id: 'master_hearth', label: 'Stone Hearth & Amethyst', x: 0.74, y: 0.56, w: 0.18, h: 0.38, kind: 'LORE', title: 'Resonant Amethyst Hearthstone', story: 'Luminous lavender amethyst glows beside the river-stone fireplace—and whenever Fluff purrs nearby, the crystal shimmers softly!' },
        { id: 'master_tub', label: 'Copper Soaking Tub', x: 0.89, y: 0.60, w: 0.14, h: 0.38, kind: 'LORE', title: 'Candlelit Copper Tub', story: 'Through the arched stone doorway waits a hammered copper soaking tub warmed by glowing pillar candles.' },
      ],
    },
    RISING_SPOON: {
      id: 'RISING_SPOON', title: 'The Rising Spoon', subtitle: "Quantum Chalkboard & Tilly's Steampunk Oven",
      image: `${imgPath('img_room_rising_spoon.jpg')}?v=20261216a`, aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'RISING_SPOON', puzzleType: 'OVEN_DIAL_LOCK',
      exterior: {
        title: 'The Rising Spoon — Storefront', subtitle: "Tap the glowing front door to step inside Tilly's bakery",
        image: imgPath('img_ext_rising_spoon.jpg'), aspect: 1376 / 768, naturalW: 1376, naturalH: 768,
        introStory: 'Golden light pours through the frosted bakery windows of The Rising Spoon beneath snow-draped Tudor gables! Tap the wooden front door to step inside!',
        hotspots: [
          { id: 'ext_rising_door', label: 'Enter The Rising Spoon', x: 0.645, y: 0.66, w: 0.18, h: 0.42, kind: 'ENTER_INTERIOR' },
          { id: 'ext_rising_win', label: 'Pastry Display Window', x: 0.40, y: 0.59, w: 0.18, h: 0.28, kind: 'LORE', title: 'Fresh Daily Pastries', story: 'Golden braided loaves, flaky croissants, and frosted holiday buns glow warmly behind the multipaned bakery glass.' },
          { id: 'ext_rising_lantern', label: 'Wreath-Trimmed Streetlamp', x: 0.11, y: 0.45, w: 0.14, h: 0.56, kind: 'LORE', title: "Snowy Sidewalk Outside Tilly's", story: 'A vintage iron streetlamp wrapped in evergreen wreath lights the brick sidewalk where Fluff shivered beside the warm bakery vent!' },
        ],
      },
      introStory: "The brass door bell chimes over a wave of cinnamon and butter! Check the arched snowy window on the left—something tiny is sparkling in the snowbank—then grab the Honey Jar and Quantum Menu note to calm Tilly's steampunk oven!",
      nextRoomId: 'GRAVY_TRAIN', exitLabel: 'Visit Whistle-Stop Kitchen',
      hotspots: [
        { id: 'bakery_snowbank_window', label: 'Arched Snowy Window (Fluff!)', x: 0.11, y: 0.25, w: 0.20, h: 0.36, kind: 'RESCUE_FLUFF', title: 'Rescued: Fluff!', story: 'Outside the arched snowy window beside the steaming exhaust grate, you scoop up a shivering white puffball! Warmed in your scarf, it puffs into a living marshmallow with sapphire-blue eyes and hops right into your coat pocket!' },
        { id: 'bakery_honey_jars', label: 'Curved Pastry Case & Honey', x: 0.19, y: 0.57, w: 0.26, h: 0.34, kind: 'FIND_ITEM', itemId: 'CRYSTALLIZED_HONEY', title: 'Found: Crystallized Honey!', story: "Beside Tilly's curved glass pastry case piled high with Schrödinger's Croissants, you scoop a warm jar of sweet Crystallized Honey—perfect for perking up your shivering pocket puffball!" },
        { id: 'bakery_quantum_note', label: "Today's Quantum Menu Board", x: 0.775, y: 0.245, w: 0.20, h: 0.38, kind: 'FIND_ITEM', itemId: 'LAB_NOTEBOOK', title: 'Found: Quantum Menu & Lab Note!', story: "Scribbled on Tilly's framed Quantum Menu board is Frank's brass-dial calibration order: Snowflake, Candy Cane, Cinnamon Swirl, Golden Star!" },
        { id: 'bakery_tilly', label: "Tilly's Pastry Counter", x: 0.47, y: 0.64, w: 0.32, h: 0.22, kind: 'CHOICE', choiceId: 'RISING_SPOON_BAKE' },
        { id: 'bakery_opinionated_oven', label: 'Steampunk Brick & Brass Oven', x: 0.515, y: 0.37, w: 0.24, h: 0.30, kind: 'PUZZLE', puzzleType: 'OVEN_DIAL_LOCK', requiresFluff: true, missingFluffPrompt: "Tilly's massive steampunk oven gives a moody whir—and look out the arched snowy window on the left! Something tiny and sparkling is shivering in the snowbank outside!", requiredItems: ['CRYSTALLIZED_HONEY'], missingPrompt: 'Fluff is curled in your pocket, still a little chilly! Grab the Crystallized Honey by the curved glass pastry case on the left to perk Fluff up and steady the oven dials.', solvedMessage: "DING! Tilly's steampunk oven pops open with golden cinnamon-cherry mini pastries! Fluff purrs happily as you head to Whistle-Stop World Kitchen!" },
      ],
    },
    GRAVY_TRAIN: {
      id: 'GRAVY_TRAIN', title: 'Whistle-Stop World Kitchen', subtitle: '4 Cuisine Train Counters (México, Italia, Ireland & China) + Dessert World',
      image: `${imgPath('img_room_gravy_train.jpg')}?v=20261214j`, aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'WHISTLE_STOP', puzzleType: 'TRAIN_CHIMES',
      exterior: {
        title: 'Whistle-Stop World Kitchen — Exterior', subtitle: 'Tap the glowing double entrance to step inside',
        image: imgPath('img_ext_whistle_stop.jpg'), aspect: 1376 / 768, naturalW: 1376, naturalH: 768,
        introStory: 'Steam puffs merrily from the brick chimneys and brass locomotive sign of Whistle-Stop World Kitchen! Tap the glowing double doorway to step inside for toy-train dinner!',
        hotspots: [
          { id: 'ext_ws_door', label: 'Enter Whistle-Stop Kitchen', x: 0.50, y: 0.65, w: 0.14, h: 0.28, kind: 'ENTER_INTERIOR' },
          { id: 'ext_ws_sign', label: 'Steaming Locomotive Sign', x: 0.51, y: 0.46, w: 0.22, h: 0.16, kind: 'LORE', title: "Walt & Sylvie's Sign", story: 'Crowned with a miniature steaming locomotive, the carved timber sign puffs real curls of warm steam into the twilight!' },
          { id: 'ext_ws_porch', label: 'Garland-Lit Dining Porch', x: 0.28, y: 0.61, w: 0.24, h: 0.24, kind: 'LORE', title: 'Glowing Dining Windows', story: 'Through the warm brick-framed windows you can hear tiny brass train whistles and laughter!' },
        ],
      },
      introStory: "All aboard! Tap any of the 4 miniature train counters (México, Italia, Ireland, or China) to play Whistle-Stop Express, browse Dessert World & Drinks Self-Serve, and find Walt's Conductor Key & Sylvie's Route Schedule!",
      nextRoomId: 'SECRET_LAB', exitLabel: 'Explore Secret Rock Lab',
      hotspots: [
        { id: 'track_mexico', label: 'Play Express (México)', x: 0.16, y: 0.57, w: 0.15, h: 0.14, kind: 'LAUNCH_EXPRESS' },
        { id: 'track_italia', label: 'Play Express (Italia)', x: 0.365, y: 0.57, w: 0.15, h: 0.14, kind: 'LAUNCH_EXPRESS' },
        { id: 'track_ireland', label: 'Play Express (Ireland)', x: 0.635, y: 0.57, w: 0.15, h: 0.14, kind: 'LAUNCH_EXPRESS' },
        { id: 'track_china', label: 'Play Express (China)', x: 0.855, y: 0.57, w: 0.15, h: 0.14, kind: 'LAUNCH_EXPRESS' },
        { id: 'train_shelves', label: 'México Brass Locomotive', x: 0.14, y: 0.78, w: 0.18, h: 0.22, kind: 'FIND_ITEM', itemId: 'CONDUCTOR_KEY', title: "Found: Walt's Conductor Key!", story: "Tucked behind the brass steam dome of the México Express locomotive on the left counter is Walt Bellwether's gleaming Conductor Key!" },
        { id: 'train_italia_front', label: 'Italia Toy-Train Counter', x: 0.365, y: 0.78, w: 0.18, h: 0.22, kind: 'LAUNCH_EXPRESS' },
        { id: 'train_diorama', label: 'Ireland Castle & Cottage Diorama', x: 0.635, y: 0.78, w: 0.18, h: 0.22, kind: 'FIND_ITEM', itemId: 'TRAIN_SCHEDULE', title: "Found: Sylvie's Route Schedule!", story: "Nestled beside the miniature stone castle and thatched Irish cottage is Sylvie's route card listing the 4-chime dispatch sequence: Tuscan Red, Dessert Gold, Irish Pine, then Frost Blue!" },
        { id: 'train_walt_zoey', label: 'Central Open Kitchen', x: 0.505, y: 0.37, w: 0.18, h: 0.22, kind: 'CHOICE', choiceId: 'GRAVY_TRAIN_TEST' },
        { id: 'train_dessert_world', label: 'Dessert World Fountain', x: 0.81, y: 0.39, w: 0.16, h: 0.16, kind: 'LORE', title: 'Dessert World & Carousel', story: 'A cascading chocolate fountain and carousel of mini tarts glow beneath the brick Dessert World arch!' },
        { id: 'train_drinks_bar', label: 'Drinks Self-Serve', x: 0.95, y: 0.41, w: 0.09, h: 0.15, kind: 'LORE', title: 'Drinks Self-Serve Station', story: 'Three glowing beverage dispensers pour chilled citrus punch, spiced apple cider, and cranberry fizz!' },
        { id: 'train_chime_box', label: 'Track Chime Switchboard', x: 0.86, y: 0.78, w: 0.18, h: 0.22, kind: 'PUZZLE', puzzleType: 'TRAIN_CHIMES', requiredItems: ['CONDUCTOR_KEY'], missingPrompt: "Four gleaming railway signal bells sit along the China loop rail, locked tight! Check the México brass locomotive on the bottom-left for Walt's Conductor Key.", solvedMessage: "DING-DING! Every locomotive glides smoothly past Dessert World's chocolate fountain! Walt hands you a Copper Coupling Lead for Finn's Secret Rock Lab!", rewardItemId: 'COPPER_LEAD' },
      ],
    },
    APOTHECARY: {
      id: 'APOTHECARY', title: 'The Pebble & Pestle', subtitle: 'Faraday Falls Apothecary & Glowing Minerals',
      image: `${imgPath('img_room_apothecary_cellar.jpg')}?v=20261216a`, aspect: 1448 / 1086, naturalW: 1448, naturalH: 1086, effectId: 'APOTHECARY',
      exterior: {
        title: 'The Pebble & Pestle — Storefront', subtitle: "Tap the wreath-hung oak door to step inside Tom's apothecary",
        image: imgPath('img_ext_pebble_pestle.jpg'), aspect: 1376 / 768, naturalW: 1376, naturalH: 768,
        introStory: 'Warm golden light glows through the stone-and-timber windows of The Pebble & Pestle! Tap the wreath-hung wooden door to step inside!',
        hotspots: [
          { id: 'ext_apoth_door', label: 'Enter The Pebble & Pestle', x: 0.50, y: 0.64, w: 0.14, h: 0.44, kind: 'ENTER_INTERIOR' },
          { id: 'ext_apoth_win', label: 'Herb & Crystal Window', x: 0.25, y: 0.56, w: 0.30, h: 0.56, kind: 'LORE', title: 'Hanging Herbs & Geodes', story: 'Fragrant rosemary and lavender hang above glass mortar-and-pestle displays and glowing quartz geodes.' },
          { id: 'ext_apoth_sign', label: 'Hanging Apothecary Sign', x: 0.64, y: 0.25, w: 0.16, h: 0.22, kind: 'LORE', title: 'Salves, Tinctures & Minerals', story: "Hand-painted with a mortar, pestle, and smooth mountain stones, Tom's wrought-iron sign creaks gently in the winter breeze." },
        ],
      },
      introStory: 'Trailing ivy and apothecary jars line the warm oak shelves, a glowing copper-and-amber alembic bubbles beneath the brick arch, and luminous quartz, amethyst, and labradorite crystals pulse on the right whenever Fluff peeks out!',
      nextRoomId: 'MAIN_STREET', exitLabel: 'Step Out to Main Street',
      hotspots: [
        { id: 'apoth_cellar', label: 'Glowing Crystal Cabinet', x: 0.87, y: 0.56, w: 0.24, h: 0.34, kind: 'LORE', title: 'Upper Ridge Glowing Minerals', story: "Tom's quartz, amethyst, and labradorite crystal specimens flare brightly whenever Fluff hops near—just like the Battery Bedrock vein under the Sterling house!" },
        { id: 'apoth_herbs', label: 'Herb & Mineral Shelves', x: 0.35, y: 0.27, w: 0.18, h: 0.28, kind: 'LORE', title: 'Greenhouse Meets Pharmacy', story: "Trailing ivy, citrine geodes, botanical herbariums, and rows of amber tincture bottles fill Tom's oak cabinets." },
        { id: 'apoth_tom', label: 'Copper Alembic & Tom', x: 0.515, y: 0.31, w: 0.17, h: 0.26, kind: 'CHOICE', choiceId: 'APOTHECARY_REMEDY' },
        { id: 'apoth_salve', label: 'Mix Two-Rock Salve', x: 0.34, y: 0.60, w: 0.34, h: 0.28, kind: 'APOTHECARY_SALVE' },
      ],
    },
    CLOCKWORK_MERCANTILE: {
      id: 'CLOCKWORK_MERCANTILE', title: 'Clockwork Mercantile', subtitle: 'Faraday Falls General Grocery & Rotating Aisle',
      image: imgPath('img_mercantile_cereal.jpg') + '?v=20261214k', aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'GENERAL_GROCERY',
      exterior: {
        title: 'Clockwork Mercantile — Storefront', subtitle: 'Tap the wreath-trimmed double doors to step inside',
        image: imgPath('img_ext_clockwork_mercantile.jpg'), aspect: 1376 / 768, naturalW: 1376, naturalH: 768,
        introStory: "Interlocking brass clockwork gears gleam in the left display window of Mabel & Jasper's General Grocery! Tap the double oak doors to step inside!",
        hotspots: [
          { id: 'ext_merc_door', label: 'Enter Clockwork Mercantile', x: 0.50, y: 0.64, w: 0.18, h: 0.38, kind: 'ENTER_INTERIOR' },
          { id: 'ext_merc_gears', label: 'Brass Clockwork Window', x: 0.28, y: 0.58, w: 0.20, h: 0.34, kind: 'LORE', title: "Jasper's Window Clockwork", story: 'Slowly turning brass cogs tick serenely behind frosted glass—hinting at the motorized carousel shelves humming inside!' },
          { id: 'ext_merc_provisions', label: 'Provisions & Scales Window', x: 0.72, y: 0.58, w: 0.20, h: 0.34, kind: 'LORE', title: "Mabel's Winter Provisions", story: 'Wooden produce crates, tied flour sacks, and a polished vintage counter scale glow beneath evergreen garlands.' },
        ],
      },
      introStory: "Welcome to Mabel & Jasper's General Grocery! Click any category button above or on the brass Aisle Control register to spin the rotating cylindrical shelves, then inspect items on each shelf!",
      nextRoomId: 'MAIN_STREET', exitLabel: 'Step Out to Downtown',
      hotspots: [
        { id: 'merc_produce', label: 'Timber Produce Island', x: 0.31, y: 0.74, w: 0.32, h: 0.34, kind: 'LORE', title: "Mabel's Harvest Island", story: 'Heaped crates of russet potatoes, crisp carrots, golden onions, and sunflowers anchor the heart of the mercantile.' },
        { id: 'merc_dry', label: 'Hardware & Wool Sweaters', x: 0.14, y: 0.40, w: 0.24, h: 0.36, kind: 'LORE', title: 'Provisions & Knitwear', story: 'Cozy Fair Isle sweaters, iron lanterns, hand tools, and mason jars line the warm oak wall.' },
        { id: 'merc_exit_door', label: 'Exit to Storefront', x: 0.94, y: 0.52, w: 0.12, h: 0.54, kind: 'EXIT_TO_EXTERIOR' },
      ],
    },
    LITTLE_SPROUTS_DEPOT: {
      id: 'LITTLE_SPROUTS_DEPOT', title: 'Little Sprouts Depot', subtitle: 'Tree-Canopy Daycare, Sensory Garden & Train Table',
      image: imgPath('img_room_little_sprouts_depot.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'LITTLE_SPROUTS',
      introStory: 'Giant leafy indoor branches arch above storybook cottages, a bubbling stone Sensory Garden waterfall, a rainbow Music Wall, and a mountain wooden train table!',
      nextRoomId: 'MAIN_STREET', exitLabel: 'Step Out to Main Street',
      hotspots: [
        { id: 'sprouts_garden', label: 'Sensory Garden Waterfall', x: 0.55, y: 0.62, w: 0.22, h: 0.24, kind: 'LORE', title: 'Mossy Sensory Garden', story: 'Cool mountain water trickles over smooth river pebbles surrounded by lavender, ferns, and tree-stump stools.' },
        { id: 'sprouts_train', label: 'Wooden Train Table', x: 0.82, y: 0.72, w: 0.26, h: 0.24, kind: 'LORE', title: 'Miniature Train Table', story: "A red-and-yellow wooden locomotive winds through twin mountain tunnels—modeled right after Walt & Sylvie's Whistle-Stop World Kitchen!" },
        { id: 'sprouts_music', label: 'Rainbow Music Wall', x: 0.80, y: 0.48, w: 0.16, h: 0.24, kind: 'LORE', title: 'Acoustic Chime & Rhythm Wall', story: "Rainbow xylophone bars, copper wind chimes, and bongo drums make Fluff's tiny ears twitch in rhythm!" },
        { id: 'sprouts_cottages', label: 'Storybook Cottages', x: 0.44, y: 0.40, w: 0.34, h: 0.24, kind: 'LORE', title: 'Four Learning Cottages', story: "Discovery Lodge, Creative Cottage, Builders' Barn, and Storybook Room tuck warmly beneath the giant canopy tree!" },
        { id: 'sprouts_nap_loft', label: 'Starry Cloud Nap Loft', x: 0.88, y: 0.22, w: 0.22, h: 0.20, kind: 'LORE', title: 'Glowing Cloud Canopy Nap Loft', story: 'Up a sturdy timber rail floats a peaceful twilight balcony painted with golden stars and soft glowing clouds!' },
      ],
    },
    FARADAY_ACADEMY: {
      id: 'FARADAY_ACADEMY', title: 'Faraday Academy', subtitle: 'Timber Main Hall, Moon Lab & Planetarium Dome',
      image: `${imgPath('img_room_faraday_academy.jpg')}?v=20261217a`, aspect: 1448 / 1086, naturalW: 1448, naturalH: 1086, effectId: 'NONE',
      introStory: "Golden twilight illuminates Faraday Academy beneath the roaring cliffs of Faraday Falls! A gleaming brass orrery hangs inside the timber Main Hall, the Moon Lab's glass planetarium dome and radio dish crown the science wing, and wildflower beds frame the flagstone courtyard!",
      nextRoomId: 'MAIN_STREET', exitLabel: 'Step Out to Downtown',
      hotspots: [
        { id: 'academy_main_hall', label: 'Faraday Academy Main Hall', x: 0.425, y: 0.46, w: 0.26, h: 0.36, kind: 'LORE', title: 'Faraday Academy Main Hall & Orrery', story: 'Behind the carved timber archway and glass atrium rise towering library shelves and a suspended brass solar-system orrery—the warm hub where Zoey, Rose, and Lily trade lab notes between classes!' },
        { id: 'academy_moon_lab', label: 'Moon Lab & Planetarium Dome', x: 0.74, y: 0.45, w: 0.25, h: 0.32, kind: 'LORE', title: 'The Moon Lab & Geodesic Dome', story: "Beneath the starry glass planetarium dome sits Faraday Academy's famous Moon Lab! Through the glowing ground-floor windows you can spot a student-built lunar rover, brass refractor telescope, and illuminated crater maps." },
        { id: 'academy_water_tower', label: 'Faraday Falls Water Tower & Dish', x: 0.915, y: 0.25, w: 0.16, h: 0.26, kind: 'LORE', title: 'Campus Radio Dish & Water Tower', story: "Beside the timber Faraday Falls water tower, the Academy's rooftop radio dish listens for deep-space murmurs—and occasionally picks up the harmonic hum of the valley's Battery Bedrock!" },
        { id: 'academy_waterfall_ridge', label: 'Faraday Falls Cliff & Waterfall', x: 0.65, y: 0.19, w: 0.19, h: 0.14, kind: 'LORE', title: 'Sunlit Faraday Falls Cataract', story: "High above the evergreen ridge, Faraday Falls plunges down sun-gilded basalt cliffs into the mist-veiled gorge that powers the town's legends and mineral springs." },
        { id: 'academy_flag_bikes', label: 'Academy Banner & Student Bike Rack', x: 0.18, y: 0.52, w: 0.17, h: 0.36, kind: 'LORE', title: "Purple 'FA' Banner & Mountain Mural", story: 'Beneath the fluttering purple-and-gold Faraday Academy flag and painted mountain peak mural, student bicycles line the iron rack beside glowing timber path lanterns.' },
        { id: 'academy_courtyard_garden', label: 'Wildflower Courtyard & Benches', x: 0.80, y: 0.74, w: 0.32, h: 0.22, kind: 'LORE', title: 'Lantern-Lit Wildflower Courtyard', story: 'Stone-edged garden beds overflowing with purple lupines, pink blossoms, and blue hydrangeas border the winding flagstone plaza—just a short stroll from Little Sprouts Depot next door!' },
      ],
    },
    SLEDDING_HILL: {
      id: 'SLEDDING_HILL', title: 'Sterling Sledding Hill', subtitle: 'Back Porch, Vintage Runner Sled & Frozen Lake',
      image: imgPath('img_room_sledding_hill.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'OUTDOOR_SNOW',
      introStory: 'Step onto the fairy-lit timber back porch! Fresh twin runner tracks swoop down the snowy hillside toward the frozen alpine lake while a vintage wooden sled waits beside the snowman.',
      nextRoomId: 'SMART_HOUSE', exitLabel: 'Step Back Inside',
      hotspots: [
        { id: 'sled_runner', label: 'Vintage Runner Sled', x: 0.20, y: 0.80, w: 0.28, h: 0.24, kind: 'LORE', title: 'Vintage Wooden Sled', story: 'Polished varnished slats and curved steel runners sit ready on the snowy deck—Zoey and Ayla claimed it on day one!' },
        { id: 'sled_snowman', label: 'Knitted-Hat Snowman', x: 0.84, y: 0.64, w: 0.20, h: 0.34, kind: 'LORE', title: "Ayla & Zoey's Snowman", story: 'Crowned with a pom-pom beanie, red scarf, carrot nose, and pinecone buttons, guarding the top of the sled run!' },
        { id: 'sled_valley', label: 'Frozen Alpine Lake', x: 0.54, y: 0.56, w: 0.32, h: 0.30, kind: 'LORE', title: 'Faraday Valley View', story: 'Fresh sled tracks curve between snow-laden evergreens down toward the frozen lake and jagged winter peaks.' },
        { id: 'sled_porch_chair', label: 'Lantern-Lit Porch Chair', x: 0.09, y: 0.46, w: 0.18, h: 0.38, kind: 'LORE', title: "Lyra's Hot-Cocoa Cheering Perch", story: 'Beneath twinkling icicle lights and a warm wrought-iron lantern sits an Adirondack chair draped in a red tartan blanket.' },
      ],
    },
    SECRET_LAB: {
      id: 'SECRET_LAB', title: 'Sterling Rock Lab', subtitle: 'Stone-Arched Vault & Battery Bedrock Vein',
      image: imgPath('img_room_secret_basement_lab.jpg'), aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'ROCK_LAB', puzzleType: 'BEDROCK_SWITCHBOARD',
      introStory: 'Behind the living-room bookcase lies a stone-arched subterranean lab! Grab a Battery Bedrock Crystal from the glowing cyan wall vein, chat with Finn, and hook up the Copper Lead to the switchboard!',
      nextRoomId: 'MAIN_STREET', exitLabel: 'Step Out to Main Street',
      hotspots: [
        { id: 'lab_crystal_vein', label: 'Glowing Battery Bedrock Vein', x: 0.26, y: 0.38, w: 0.18, h: 0.32, kind: 'FIND_ITEM', itemId: 'RIDGE_CRYSTAL', title: 'Found: Battery Bedrock Crystal!', story: "Pulsing with electric cyan radiance inside the rocky wall, the Battery Bedrock vein makes Fluff's fur puff twice as bright! You lift a loose translucent crystal." },
        { id: 'lab_distill', label: 'Copper Distillation Column', x: 0.12, y: 0.56, w: 0.16, h: 0.34, kind: 'LORE', title: 'Geothermal Copper Stills', story: "Burnished copper pipes and bubbling flasks feed Finn's fractional-distillation coffee experiments!" },
        { id: 'lab_instruments', label: 'Brass Telescope & Cabinets', x: 0.58, y: 0.52, w: 0.18, h: 0.28, kind: 'LORE', title: 'Benevolent Overlord Instruments', story: 'A brass telescope, test-tube racks, glowing Edison filaments, and crystal specimen cabinets fill the arched stone vault!' },
        { id: 'lab_finn', label: "Finn's Blueprint Bench", x: 0.84, y: 0.82, w: 0.28, h: 0.26, kind: 'CHOICE', choiceId: 'THINK_TANK_SECRET' },
        { id: 'lab_bedrock_panel', label: 'Bedrock Coupling Switchboard', x: 0.43, y: 0.54, w: 0.11, h: 0.22, kind: 'PUZZLE', puzzleType: 'BEDROCK_SWITCHBOARD', requiredItems: ['COPPER_LEAD'], missingPrompt: 'The vintage brass switchboard needs a Copper Coupling Lead to link the bedrock energy! Solve the Track Chime Switchboard at Whistle-Stop World Kitchen to earn the Copper Lead.', solvedMessage: "WOOHOO! All six holiday bulbs blaze without a single flicker! The Benevolent Overlord purrs warmly, and Main Street's holiday lights beckon outside!" },
      ],
    },
    MAIN_STREET: {
      id: 'MAIN_STREET', title: 'Downtown Faraday Falls', subtitle: 'Holiday Tree Plaza & Downtown Shops',
      image: `${imgPath('img_room_main_street_faraday.jpg')}?v=20261217a`, aspect: 1672 / 941, naturalW: 1672, naturalH: 941, effectId: 'OUTDOOR_SNOW', puzzleType: 'RESONANT_RINGS',
      introStory: "Snowflakes drift across Downtown Faraday Falls' lantern-lit brick plaza! Pick up Tom's Two-Rock Charm by the glowing storefronts on the left, share a holiday toast by the Downtown Faraday Falls stone sign on the right, and align the starlight rings on the Grand Holiday Tree!",
      nextRoomId: 'FINALE', exitLabel: 'Read Faraday Falls Finale!',
      hotspots: [
        { id: 'square_ridge', label: 'Faraday Falls Ridge & Waterfall', x: 0.81, y: 0.23, w: 0.18, h: 0.19, kind: 'LORE', title: 'The Glowing Valley Ridge', story: 'High above the snow-blanketed roofs, the waterfall and upper ridge shimmer under the winter stars.' },
        { id: 'square_apothecary_store', label: "Tom's Apothecary & General Store", x: 0.175, y: 0.51, w: 0.28, h: 0.30, kind: 'FIND_ITEM', itemId: 'MINERAL_CHARM', title: "Found: Tom's Two-Rock Charm!", story: "Tom steps out laughing about 'Fly Me to the Moon,' while Mabel & Jasper hand you hot cocoa plus Tom's crimson-ribboned Two-Rock Charm for the Grand Tree!" },
        { id: 'square_neighbors', label: 'Downtown Plaza & Friends', x: 0.865, y: 0.75, w: 0.24, h: 0.28, kind: 'CHOICE', choiceId: 'MAIN_STREET_TOAST' },
        { id: 'square_grand_tree', label: 'Grand Holiday Tree', x: 0.635, y: 0.39, w: 0.21, h: 0.48, kind: 'PUZZLE', puzzleType: 'RESONANT_RINGS', requiredItems: ['RIDGE_CRYSTAL', 'MINERAL_CHARM'], missingPrompt: "To crown Faraday Falls' Grand Holiday Tree, you need both the Battery Bedrock Crystal (from Sterling Rock Lab) and Tom's Two-Rock Charm (from the shops on the left)!", solvedMessage: 'MAGNIFICENT! A warm halo of Christmas starlight sweeps across every cottage, bakery oven, apothecary greenhouse, and toy-train track in Faraday Falls!' },
        { id: 'square_bakery_door', label: 'Step Into Rising Spoon', x: 0.93, y: 0.46, w: 0.13, h: 0.22, kind: 'TRANSITION', target: 'RISING_SPOON' },
      ],
    },
  };

  const BOOK_CHAPTERS = [
    {
      num: 1,
      title: 'The Twin-Turret House',
      roomId: 'EXTERIOR',
      tag: 'Sterling Smart House',
      image: imgPath('img_scene_01_house_exterior.jpg'),
      excerpt:
        'Snow drifted lazily past the twin slate turrets of the Sterling house as Lyra stepped out of the car. The nervous realtor shoved a tattered lab notebook into her hands like an unexploded firework, wished them luck with "The Benevolent Overlord," and drove off before the porch lights even finished dimming.',
    },
    {
      num: 2,
      title: 'Welcome Home, Overlord',
      roomId: 'PORCH',
      tag: 'Front Porch',
      image: imgPath('img_scene_02_porch_open_door.jpg'),
      excerpt:
        'Warm lantern glow spilled across the blue clapboard siding while the smart-home keypad blinked a cheerful sapphire hello. Behind the stained-glass door waited a house with opinions about boots, thermostats, and exactly when dinner ought to vanish.',
    },
    {
      num: 3,
      title: 'The Great Mudroom Wash',
      roomId: 'MUDROOM',
      tag: 'Mudroom Console',
      image: imgPath('img_scene_04_mudroom_clean.jpg'),
      excerpt:
        'The moment Finn dropped his muddy sneakers on the tiled floor sensor, the smart mudroom sprang to life with a dramatic hiss and cascade of warm rinse water. Only sorting every parka, mitten, scarf, and boot into its cubby convinced the brass SYSTEM START console to unlock the house.',
    },
    {
      num: 4,
      title: 'Buttons, Hearth & Pantry',
      roomId: 'SMART_HOUSE',
      tag: 'Smart House Interior',
      image: imgPath('img_room_smart_house_great_room.jpg'),
      excerpt:
        '"Don\'t worry, Mom—I\'ll test every switch! For science!" Zoey bounced onto the sectional as the Stealth TV glided down, the Instant Hearth crackled, and the motorized kitchen pantry spun a gleaming brass override key right past their noses.',
    },
    {
      num: 5,
      title: 'The 25-Foot Secret Tunnel',
      roomId: 'KIDS_WING',
      tag: "Kids' Wing",
      image: imgPath('img_room_kids_ayla_aurora.jpg'),
      excerpt:
        'Hidden beside Finn\'s glowing Aurora Lab and Zoey\'s Starry Nest ran a fairy-lit cedar tunnel winding twenty-five feet straight into the ocean-blue bathroom—complete with a bubble tub that never quite knew when to stop.',
    },
    {
      num: 6,
      title: 'Turret Window Over the Valley',
      roomId: 'MASTER_SUITE',
      tag: 'Master Suite',
      image: imgPath('img_room_master_suite.jpg'),
      excerpt:
        'From the upstairs bay window, all of Faraday Falls sparkled like a snow globe under twilight pine trees. A quiet chime drifted across the frosty valley, beckoning Lyra toward the bakery lights on Main Street.',
    },
    {
      num: 7,
      title: 'Fluff in the Snowbank',
      roomId: 'RISING_SPOON',
      tag: 'The Rising Spoon',
      image: imgPath('img_ext_rising_spoon.jpg'),
      excerpt:
        'Half-buried in a powdery snowbank beside Tilly\'s bakery door sat a shivering, pocket-sized puffball with luminous sapphire eyes. One dab of warm honey perked Fluff right up—and tucked safely into Lyra\'s coat pocket, he purred like a tiny dynamo.',
    },
    {
      num: 8,
      title: "Frank's Opinionated Oven",
      roomId: 'RISING_SPOON',
      tag: 'Bakery Puzzle',
      image: `${imgPath('img_room_rising_spoon.jpg')}?v=20261216a`,
      excerpt:
        'Inside The Rising Spoon, cinnamon steam curled past Tilly\'s framed Quantum Menu while Frank\'s brass-dialed steampunk oven grumbled in protest. Aligning Snowflake, Candy Cane, Cinnamon Swirl, and Golden Star coaxed out the fluffiest winter pastries in town.',
    },
    {
      num: 9,
      title: 'All Aboard the Gravy Train',
      roomId: 'GRAVY_TRAIN',
      tag: 'Whistle-Stop World Kitchen',
      image: `${imgPath('img_room_gravy_train.jpg')}?v=20261214j`,
      excerpt:
        'Miniature steam locomotives chugged around glowing dioramas of México, Italia, Ireland, and China—delivering piping-hot cloches right to the counters while Dessert World sparkled beside Drinks Self-Serve.',
    },
    {
      num: 10,
      title: 'The Rotating Aisle System',
      roomId: 'CLOCKWORK_MERCANTILE',
      tag: 'Clockwork Mercantile',
      image: imgPath('img_room_clockwork_mercantile.jpg'),
      excerpt:
        'Mabel and Jasper\'s General Grocery smelled of fresh potatoes, wool sweaters, and brass oil. Press a button on the sloped Aisle Control register, and overhead clockwork gears whirred to spin Cereal, Dry Goods, Baking, Canned, Snacks, and Household right into the archway.',
    },
    {
      num: 11,
      title: "Tom's Two-Rock Apothecary",
      roomId: 'APOTHECARY',
      tag: 'Faraday Apothecary',
      image: `${imgPath('img_room_apothecary_cellar.jpg')}?v=20261216a`,
      excerpt:
        'Beneath hanging lavender bundles and a bubbling violet alembic, Tom ground mountain minerals for a soothing two-rock salve. When Fluff peeked from Lyra\'s pocket, the Upper Ridge crystals on the far shelf flared bright sapphire in answer.',
    },
    {
      num: 12,
      title: 'Under the Canopy Tree',
      roomId: 'LITTLE_SPROUTS_DEPOT',
      tag: 'Little Sprouts Depot',
      image: imgPath('img_room_little_sprouts_depot.jpg'),
      excerpt:
        'Giant indoor boughs arched over four cozy storybook cottages, a trickling stone sensory garden, a rainbow music wall, and a mountain wooden train table modeled lovingly after Walt and Sylvie\'s railway.',
    },
    {
      num: 13,
      title: 'Moon Lab at Faraday Academy',
      roomId: 'FARADAY_ACADEMY',
      tag: 'Faraday Academy',
      image: `${imgPath('img_room_faraday_academy.jpg')}?v=20261217a`,
      excerpt:
        'Beneath a glass geodesic planetarium dome and roaring canyon waterfall, students steer a lunar rover inside the Moon Lab while the rooftop radio dish listens to the valley\'s harmonic hum.',
    },
    {
      num: 14,
      title: 'Twilight on Sledding Hill',
      roomId: 'SLEDDING_HILL',
      tag: 'Sterling Sledding Hill',
      image: imgPath('img_room_sledding_hill.jpg'),
      excerpt:
        'Twin wooden runner tracks curved past the fairy-lit back porch down toward the frozen alpine lake. Zoey launched first with a triumphant laugh while Finn sketched trajectory angles in the snow.',
    },
    {
      num: 15,
      title: 'The Battery Bedrock Vein',
      roomId: 'SECRET_LAB',
      tag: 'Secret Basement Lab',
      image: imgPath('img_room_secret_basement_lab.jpg'),
      excerpt:
        'Down behind the workbench pulsed a subterranean crystal vein humming at the exact harmonic frequency of Fluff\'s purr. Wiring Finn\'s copper lead into the bedrock switchboard steadied the whole valley\'s quirky power grid.',
    },
    {
      num: 16,
      title: 'Downtown Faraday Falls Aglow',
      roomId: 'MAIN_STREET',
      tag: 'Downtown Finale',
      image: `${imgPath('img_room_main_street_faraday.jpg')}?v=20261217a`,
      excerpt:
        'Snowflakes danced around the Grand Holiday Tree as neighbors gathered across Downtown Faraday Falls. Turning the three brass resonant rings lit the entire town in steady golden radiance—home at last in Faraday Falls.',
    },
  ];

  const PUZZLE_DIRECTORY = [
    {
      id: 'MUDROOM_SYSTEM',
      title: 'Mudroom Smart-Sort',
      roomId: 'MUDROOM',
      location: 'Sterling Mudroom',
      icon: '🧥',
      desc: 'Collect winter gear, sort coats, mittens & boots into smart cubbies, and trigger SYSTEM START.',
    },
    {
      id: 'SMART_HOUSE_PANEL',
      title: 'Overlord Control Panel',
      roomId: 'SMART_HOUSE',
      location: 'Sterling Smart House',
      icon: '🎛️',
      desc: 'Unlock the dining nook panel with the brass key and enter the safe 4-step house reset.',
    },
    {
      id: 'OVEN_DIAL_LOCK',
      title: 'Steampunk Oven Dials',
      roomId: 'RISING_SPOON',
      location: 'The Rising Spoon',
      icon: '🥐',
      desc: "Rescue Fluff, follow Tilly's recipe note, and calibrate Frank's 4 brass oven symbols.",
    },
    {
      id: 'TRAIN_CHIMES',
      title: 'Gravy Train 4-Chime',
      roomId: 'GRAVY_TRAIN',
      location: 'Whistle-Stop Kitchen',
      icon: '🔔',
      desc: "Match Sylvie's 4-bell dispatch melody so Walt's miniature locomotives stay on schedule.",
    },
    {
      id: 'WHISTLE_STOP_EXPRESS',
      title: 'Whistle-Stop Express Arcade',
      roomId: 'GRAVY_TRAIN',
      location: 'Moving Toy Trains',
      icon: '🚂',
      isMiniGame: true,
      desc: 'Serve progressive México, Italia, Ireland & China train orders and return empty plates!',
    },
    {
      id: 'MERCANTILE_CAROUSEL',
      title: 'Rotating Aisle System',
      roomId: 'CLOCKWORK_MERCANTILE',
      location: 'Clockwork Mercantile',
      icon: '⚙️',
      isInteractive: true,
      desc: "Spin Jasper's 6-sector cylindrical grocery carousel and discover hidden Coat Pocket treasures.",
    },
    {
      id: 'BEDROCK_SWITCHBOARD',
      title: 'Bedrock Switchboard',
      roomId: 'SECRET_LAB',
      location: 'Secret Basement Lab',
      icon: '⚡',
      desc: "Balance all 6 glowing circuit bulbs on Finn's underground Battery Bedrock panel.",
    },
    {
      id: 'RESONANT_RINGS',
      title: 'Grand Tree Resonant Rings',
      roomId: 'MAIN_STREET',
      location: 'Main Street Square',
      icon: '⭐',
      desc: 'Align the three brass harmonic rings to illuminate the Faraday Falls Holiday Tree!',
    },
    {
      id: 'HOUSE_PANTRY_DASH',
      title: 'Rotating Pantry Ingredient Dash',
      roomId: 'SMART_HOUSE',
      smartHouseView: 'KITCHEN_PANTRY',
      location: 'Sterling Kitchen & Pantry',
      icon: '🍯',
      houseMiniGame: 'PANTRY_DASH',
      desc: "Step inside the Sterling rotating wooden pantry and search across 3 illustrated carousel bays to spot hidden recipe ingredients!",
    },
    {
      id: 'HOUSE_SLEDDING_RUN',
      title: 'Sledding Hill Downhill Run',
      roomId: 'SLEDDING_HILL',
      location: 'Sterling Sledding Hill',
      icon: '🛷',
      houseMiniGame: 'SLEDDING_RUN',
      desc: 'Glide down the snowy pine slope on the vintage wooden sled, collecting cocoa mugs & snowflakes with zero time pressure!',
    },
    {
      id: 'HOUSE_BUBBLE_POP',
      title: 'Rainbow Bubble Pop',
      roomId: 'KIDS_WING',
      kidsWingView: 'OCEAN_BATHROOM',
      location: "Kids' Wing • Ocean Bathroom",
      icon: '🫧',
      houseMiniGame: 'BUBBLE_POP',
      desc: 'Pop shimmering dry-touch vanilla bubbles drifting below the jellyfish chandeliers and chain color combos!',
    },
    {
      id: 'HOUSE_CONSTELLATION_CONNECT',
      title: 'Starry Nest Constellation Connect',
      roomId: 'KIDS_WING',
      kidsWingView: 'STARRY_NEST',
      location: "Kids' Wing • Starry Nest",
      icon: '✨',
      houseMiniGame: 'CONSTELLATION_CONNECT',
      desc: "Trace glowing constellations across Ayla's domed planetarium ceiling from Cassiopeia to Fluff's secret star!",
    },
    {
      id: 'TOWN_APOTHECARY_BREW',
      title: 'Apothecary Remedy Brewing',
      roomId: 'APOTHECARY',
      location: "Tom's Faraday Falls Apothecary",
      icon: '🧪',
      houseMiniGame: 'APOTHECARY_BREW',
      desc: "Spot herbs, tinctures, and glowing crystals across Tom's shelves, then grind & distill 3 winter remedies!",
    },
    {
      id: 'TOWN_QUANTUM_BAKERY',
      title: 'Rising Spoon Quantum Bakery',
      roomId: 'RISING_SPOON',
      location: "Tilly's Rising Spoon Bakery",
      icon: '🥐',
      houseMiniGame: 'QUANTUM_BAKERY',
      desc: "Pick pastries from Tilly's Quantum Menu, warm them in the steampunk brick oven, and ring the brass bell!",
    },
    {
      id: 'TOWN_MOON_LAB',
      title: 'Moon Lab Contraptions',
      roomId: 'FARADAY_ACADEMY',
      location: 'Faraday Academy • Moon Lab',
      icon: '🔭',
      houseMiniGame: 'MOON_LAB_CONTRAPTIONS',
      desc: 'Align the Brass Orrery, tune the Moon Radio harmonic oscilloscope, and pilot the student Lunar Rover!',
    },
  ];

  const PASSPORT_STAMPS = [
    { id: 'PANTRY_DASH', title: 'Pantry Sleuth', subtitle: 'Rotating Pantry Search', location: 'Sterling Kitchen', icon: '🍯', roomId: 'SMART_HOUSE', miniGame: 'PANTRY_DASH', bronze: 150, silver: 500, gold: 720 },
    { id: 'SLEDDING_RUN', title: 'Alpine Sledder', subtitle: 'Sledding Hill Run', location: 'Sledding Hill', icon: '🛷', roomId: 'SLEDDING_HILL', miniGame: 'SLEDDING_RUN', bronze: 150, silver: 400, gold: 600 },
    { id: 'BUBBLE_POP', title: 'Rainbow Bubbler', subtitle: 'Ocean Bath Bubble Pop', location: "Kids' Ocean Bath", icon: '🫧', roomId: 'KIDS_WING', miniGame: 'BUBBLE_POP', bronze: 150, silver: 380, gold: 560 },
    { id: 'CONSTELLATION_CONNECT', title: 'Star Weaver', subtitle: 'Starry Nest Constellations', location: "Kids' Starry Nest", icon: '✨', roomId: 'KIDS_WING', miniGame: 'CONSTELLATION_CONNECT', bronze: 200, silver: 450, gold: 650 },
    { id: 'WHISTLE_STOP_EXPRESS', title: 'Express Conductor', subtitle: 'Whistle-Stop Toy Trains', location: 'Whistle-Stop Kitchen', icon: '🚂', roomId: 'GRAVY_TRAIN', isExpress: true, bronze: 1, silver: 3, gold: 6 },
    { id: 'APOTHECARY_BREW', title: 'Herbal Alchemist', subtitle: 'Herb & Crystal Remedies', location: "Tom's Apothecary", icon: '🧪', roomId: 'APOTHECARY', miniGame: 'APOTHECARY_BREW', bronze: 150, silver: 450, gold: 680 },
    { id: 'QUANTUM_BAKERY', title: 'Quantum Baker', subtitle: 'Rising Spoon Pastry Orders', location: 'The Rising Spoon', icon: '🥐', roomId: 'RISING_SPOON', miniGame: 'QUANTUM_BAKERY', bronze: 150, silver: 450, gold: 680 },
    { id: 'MOON_LAB_CONTRAPTIONS', title: 'Moon Lab Scholar', subtitle: 'Orrery, Radio & Rover', location: 'Faraday Academy', icon: '🔭', roomId: 'FARADAY_ACADEMY', miniGame: 'MOON_LAB_CONTRAPTIONS', bronze: 150, silver: 420, gold: 620 },
  ];

  const PASSPORT_BADGES = [
    { id: 'SMART_HOUSE_EXPLORER', title: 'Smart House Explorer', desc: 'Earn all 4 Sterling Smart House stamps.', icon: '🏡' },
    { id: 'MASTER_APOTHECARY', title: 'Master Apothecary', desc: "Brew winter remedies at Tom's Apothecary.", icon: '🌿' },
    { id: 'QUANTUM_PASTRY_CHEF', title: 'Quantum Pastry Chef', desc: "Serve Tilly's Quantum Menu at The Rising Spoon.", icon: '🥐' },
    { id: 'MOON_LAB_SCHOLAR', title: 'Moon Lab Scholar', desc: "Master Faraday Academy's Moon Lab contraptions.", icon: '🌙' },
    { id: 'EXPRESS_CONDUCTOR', title: 'Express Conductor', desc: 'Deliver meals on the Whistle-Stop Express.', icon: '🚂' },
    { id: 'GRAND_FARADAY_COLLECTOR', title: 'Grand Faraday Collector', desc: 'Collect all 8 House & Town stamps across Faraday Falls!', icon: '🏆' },
  ];

  FW.data = {
    IMG_BASE,
    IMG_FALLBACK_BASE,
    imgPath,
    ITEMS,
    MUDROOM_ZONES,
    MUDROOM_ITEMS,
    GROCERY_AISLES,
    BOOK_CHAPTERS,
    PUZZLE_DIRECTORY,
    PASSPORT_STAMPS,
    PASSPORT_BADGES,
    CHOICES,
    WORLD_PINS,
    WORLD_DISCOVERIES,
    ROOMS,
    OVEN_DIAL_SYMBOLS: [
      { name: 'Snowflake', icon: '❄️' },
      { name: 'Candy Cane', icon: '🍬' },
      { name: 'Cinnamon', icon: '🌀' },
      { name: 'Golden Star', icon: '⭐' },
      { name: 'Brass Bell', icon: '🔔' },
      { name: 'Pine Tree', icon: '🌲' },
    ],
    OVEN_DIAL_SOLUTION: [0, 1, 2, 3],
    TRAIN_BELLS: [
      { name: 'Tuscan', color: '#e57373' },
      { name: 'Irish', color: '#66bb6a' },
      { name: 'Dessert', color: '#ffd54f' },
      { name: 'Frost', color: '#64b5f6' },
      { name: 'Silver', color: '#cfd8dc' },
    ],
    TRAIN_CHIME_SOLUTION: [0, 2, 1, 3],
    SMART_HOUSE_CONTROLS: [
      { name: 'Mudroom Wash', sub: 'Clean boot wave', danger: false },
      { name: 'Instant Hearth', sub: 'Half-second blaze', danger: false },
      { name: 'Stealth TV', sub: 'Ceiling glider', danger: false },
      { name: 'Rotating Pantry', sub: 'Endless carousel', danger: false },
      { name: 'Unlabeled Brass', sub: 'Mystery hallway lever', danger: true },
    ],
    SMART_HOUSE_SOLUTION: [0, 1, 2, 3],
    BEDROCK_SWITCHES: [
      { name: 'Mudroom', flips: [0, 1, 3] },
      { name: 'Bubble Bath', flips: [1, 2, 4] },
      { name: 'Bedrock', flips: [3, 4, 5] },
      { name: 'Aurora', flips: [0, 2, 5] },
    ],
  };
})(window);
