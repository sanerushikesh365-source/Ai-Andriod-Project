package com.example.data

/**
 * Initial 25 anime series storefront definitions, characters, and demo series merchandise.
 * Uses only original bundled placeholder artwork keys and clearly labeled demo catalog data.
 * Admins can add unlimited additional series, characters, and products in Cloud Firestore.
 */
object AnimeSeriesSeed {

    val series: List<AnimeSeries> = listOf(
        AnimeSeries("naruto", "Naruto", "naruto", "Shonen", "Shinobi legends & village collectibles", "Demo collection of action figures, oversized hoodies, manga packs, wall scrolls, and replica cosplay accessories.", "img_ser_naruto", "#F97316", 4.9, featured = true, sortOrder = 1),
        AnimeSeries("one_piece", "One Piece", "one-piece", "Adventure", "Grand Line figures, manga & crew gear", "Demo store featuring collector statues, crew graphic tees, manga sets, keychains, and desk displays.", "img_ser_one_piece", "#00A3FF", 4.9, featured = true, sortOrder = 2),
        AnimeSeries("dragon_ball", "Dragon Ball", "dragon-ball", "Action", "High-energy battle pose statues & tees", "Demo lineup of articulated battle figures, oversized hoodies, metallic posters, and collector displays.", "img_ser_dragon_ball", "#F59E0B", 4.9, featured = true, sortOrder = 3),
        AnimeSeries("demon_slayer", "Demon Slayer", "demon-slayer", "Action", "Haori apparel, blades & foil prints", "Demo storefront with breathing-style graphic apparel, replica masks, scale figures, and hardcover manga.", "img_ser_demon_slayer", "#EC4899", 4.9, featured = true, sortOrder = 4),
        AnimeSeries("jujutsu_kaisen", "Jujutsu Kaisen", "jujutsu-kaisen", "Dark Fantasy", "Cursed energy streetwear & figures", "Demo collection highlighting battle pose figures, embroidered hoodies, acrylic charms, and art prints.", "img_ser_jujutsu_kaisen", "#8B5CF6", 4.8, featured = true, sortOrder = 5),
        AnimeSeries("attack_on_titan", "Attack on Titan", "attack-on-titan", "Dark Fantasy", "Regiment cloaks, dioramas & box sets", "Demo drops including limited collector diorama statues, scout jackets, manga volumes, and canvas wall art.", "img_ser_attack_on_titan", "#10B981", 4.9, featured = true, sortOrder = 6),
        AnimeSeries("bleach", "Bleach", "bleach", "Action", "Soul society prints, hoodies & props", "Demo selection of minimalist monochrome streetwear, articulated figures, and steel-blade display replicas.", "img_ser_bleach", "#38BDF8", 4.8, featured = true, sortOrder = 7),
        AnimeSeries("my_hero_academia", "My Hero Academia", "my-hero-academia", "Superhero", "Hero academy figures & daily merch", "Demo collection spanning chibi mini packs, varsity hoodies, backpacks, stickers, and graphic tees.", "img_feat_mha", "#22C55E", 4.8, featured = true, sortOrder = 8),
        AnimeSeries("solo_leveling", "Solo Leveling", "solo-leveling", "Fantasy", "Shadow monarch lamps, mats & statues", "Demo assortment of neon-blue LED desk lamps, shadow resin statues, extended gaming mats, and light novels.", "img_ser_solo_leveling", "#00A3FF", 4.9, featured = true, sortOrder = 9),
        AnimeSeries("death_note", "Death Note", "death-note", "Mystery", "Gothic art prints, notebooks & apparel", "Demo drop featuring collector edition manga sets, moody framed posters, hoodies, and desk accessories.", "img_cat_manga", "#94A3B8", 4.8, featured = false, sortOrder = 10),
        AnimeSeries("tokyo_ghoul", "Tokyo Ghoul", "tokyo-ghoul", "Dark Fantasy", "Mask props, street tees & artbooks", "Demo lineup of cosplay half-masks, distressed graphic tees, red-accent foil posters, and collectibles.", "img_cat_cosplay", "#F43F5E", 4.7, featured = false, sortOrder = 11),
        AnimeSeries("hunter_x_hunter", "Hunter x Hunter", "hunter-x-hunter", "Adventure", "Card collectibles, badges & figures", "Demo catalog with trading card binder kits, enamel pins, articulated figures, and manga starter packs.", "img_cat_accessories", "#10B981", 4.9, featured = false, sortOrder = 12),
        AnimeSeries("chainsaw_man", "Chainsaw Man", "chainsaw-man", "Action", "Punk graphic tees, vinyl & statues", "Demo street-inspired apparel, high-contrast posters, display busts, and collector vinyl soundtracks.", "img_cat_clothing", "#F97316", 4.8, featured = true, sortOrder = 13),
        AnimeSeries("spy_x_family", "Spy x Family", "spy-x-family", "Slice of Life", "Cozy throws, plush & chibi sets", "Demo collection with ceramic mugs, woven blankets, mini desk figures, stationery, and tote bags.", "img_cat_home_decor", "#F472B6", 4.8, featured = false, sortOrder = 14),
        AnimeSeries("one_punch_man", "One Punch Man", "one-punch-man", "Comedy", "Clean bold tees & articulated poses", "Demo storefront for poseable action figures, graphic sweatshirts, mugs, and blueprint art prints.", "img_cat_action_figures", "#FACC15", 4.7, featured = false, sortOrder = 15),
        AnimeSeries("black_clover", "Black Clover", "black-clover", "Fantasy", "Grimoire editions, hoodies & charms", "Demo lineup of fantasy cloaks, metallic keychains, collector notebooks, and manga box bundles.", "img_cat_accessories", "#A78BFA", 4.6, featured = false, sortOrder = 16),
        AnimeSeries("haikyuu", "Haikyuu", "haikyuu", "Sports", "Team jerseys, hoodies & gym bags", "Demo sports-anime lineup of court jerseys, duffel bags, chibi stands, water bottles, and posters.", "img_cat_clothing", "#FB923C", 4.8, featured = false, sortOrder = 17),
        AnimeSeries("blue_lock", "Blue Lock", "blue-lock", "Sports", "Striker tracksuits, mats & acrylics", "Demo athletic streetwear, gaming desk mats, neon poster triptychs, and collector card packs.", "img_cat_posters", "#00A3FF", 4.8, featured = false, sortOrder = 18),
        AnimeSeries("fairy_tail", "Fairy Tail", "fairy-tail", "Fantasy", "Guild emblems, pendants & manga", "Demo catalog of enamel keychains, rings, fleece throws, guild tees, and omnibus volumes.", "img_cat_accessories", "#EF4444", 4.6, featured = false, sortOrder = 19),
        AnimeSeries("fullmetal_alchemist", "Fullmetal Alchemist", "fullmetal-alchemist", "Adventure", "Alchemy pocket accessories & box sets", "Demo collector edition hardcovers, metal emblem charms, framed blueprints, and hoodies.", "img_cat_manga", "#EAB308", 4.9, featured = false, sortOrder = 20),
        AnimeSeries("sword_art_online", "Sword Art Online", "sword-art-online", "Sci-Fi", "Gaming mats, headsets & LED decor", "Demo virtual-world gaming desk pads, controller skins, LED lamps, and scale figure displays.", "img_cat_home_decor", "#38BDF8", 4.6, featured = false, sortOrder = 21),
        AnimeSeries("tokyo_revengers", "Tokyo Revengers", "tokyo-revengers", "Action", "Embroidered jackets, caps & prints", "Demo street-fashion hoodies, embroidered caps, wall scrolls, and character keychains.", "img_cat_clothing", "#F43F5E", 4.7, featured = false, sortOrder = 22),
        AnimeSeries("jojo", "JoJo's Bizarre Adventure", "jojos-bizarre-adventure", "Action", "Bold art prints, fashion & statues", "Demo museum-grade art posters, dramatic pose figures, metallic pins, and luxury hoodies.", "img_cat_posters", "#EC4899", 4.9, featured = false, sortOrder = 23),
        AnimeSeries("frieren", "Frieren", "frieren", "Fantasy", "Serene artbooks, lamps & collector sets", "Demo collection of linen-bound artbooks, ambient shrine lamps, ceramic mugs, and foil prints.", "img_cat_manga", "#67E8F9", 4.9, featured = true, sortOrder = 24),
        AnimeSeries("vinland_saga", "Vinland Saga", "vinland-saga", "Seinen", "Deluxe hardcovers & canvas wall art", "Demo oversized manga editions, woven throw blankets, canvas prints, and minimalist tees.", "img_cat_statues", "#94A3B8", 4.9, featured = false, sortOrder = 25)
    )

    val characters: List<AnimeCharacter> = listOf(
        AnimeCharacter("ch_nar_1", "naruto", "Naruto Uzumaki", "Protagonist", "Demo character tag for Naruto storefront"),
        AnimeCharacter("ch_nar_2", "naruto", "Sasuke Uchiha", "Rival", "Demo character tag for Naruto storefront"),
        AnimeCharacter("ch_nar_3", "naruto", "Kakashi Hatake", "Mentor", "Demo character tag for Naruto storefront"),
        AnimeCharacter("ch_nar_4", "naruto", "Itachi Uchiha", "Icon", "Demo character tag for Naruto storefront"),
        AnimeCharacter("ch_op_1", "one_piece", "Monkey D. Luffy", "Captain", "Demo character tag for One Piece storefront"),
        AnimeCharacter("ch_op_2", "one_piece", "Roronoa Zoro", "Swordsman", "Demo character tag for One Piece storefront"),
        AnimeCharacter("ch_op_3", "one_piece", "Sanji", "Cook", "Demo character tag for One Piece storefront"),
        AnimeCharacter("ch_op_4", "one_piece", "Portgas D. Ace", "Legend", "Demo character tag for One Piece storefront"),
        AnimeCharacter("ch_db_1", "dragon_ball", "Goku", "Hero", "Demo character tag for Dragon Ball storefront"),
        AnimeCharacter("ch_db_2", "dragon_ball", "Vegeta", "Rival", "Demo character tag for Dragon Ball storefront"),
        AnimeCharacter("ch_ds_1", "demon_slayer", "Tanjiro Kamado", "Slayer", "Demo character tag for Demon Slayer storefront"),
        AnimeCharacter("ch_ds_2", "demon_slayer", "Nezuko Kamado", "Icon", "Demo character tag for Demon Slayer storefront"),
        AnimeCharacter("ch_ds_3", "demon_slayer", "Zenitsu Agatsuma", "Slayer", "Demo character tag for Demon Slayer storefront"),
        AnimeCharacter("ch_ds_4", "demon_slayer", "Kyojuro Rengoku", "Hashira", "Demo character tag for Demon Slayer storefront"),
        AnimeCharacter("ch_jjk_1", "jujutsu_kaisen", "Satoru Gojo", "Sorcerer", "Demo character tag for Jujutsu Kaisen storefront"),
        AnimeCharacter("ch_jjk_2", "jujutsu_kaisen", "Yuji Itadori", "Hero", "Demo character tag for Jujutsu Kaisen storefront"),
        AnimeCharacter("ch_aot_1", "attack_on_titan", "Levi Ackerman", "Captain", "Demo character tag for Attack on Titan storefront"),
        AnimeCharacter("ch_aot_2", "attack_on_titan", "Eren Yeager", "Lead", "Demo character tag for Attack on Titan storefront"),
        AnimeCharacter("ch_bl_1", "bleach", "Ichigo Kurosaki", "Hero", "Demo character tag for Bleach storefront"),
        AnimeCharacter("ch_mha_1", "my_hero_academia", "Izuku Midoriya", "Hero", "Demo character tag for MHA storefront"),
        AnimeCharacter("ch_sl_1", "solo_leveling", "Sung Jinwoo", "Monarch", "Demo character tag for Solo Leveling storefront"),
        AnimeCharacter("ch_dn_1", "death_note", "L Lawliet", "Detective", "Demo character tag for Death Note storefront"),
        AnimeCharacter("ch_tg_1", "tokyo_ghoul", "Ken Kaneki", "Lead", "Demo character tag for Tokyo Ghoul storefront"),
        AnimeCharacter("ch_hxh_1", "hunter_x_hunter", "Killua Zoldyck", "Hunter", "Demo character tag for HxH storefront"),
        AnimeCharacter("ch_csm_1", "chainsaw_man", "Denji", "Hunter", "Demo character tag for Chainsaw Man storefront"),
        AnimeCharacter("ch_sxf_1", "spy_x_family", "Anya Forger", "Fan Favorite", "Demo character tag for Spy x Family storefront"),
        AnimeCharacter("ch_opm_1", "one_punch_man", "Saitama", "Hero", "Demo character tag for One Punch Man storefront"),
        AnimeCharacter("ch_bc_1", "black_clover", "Asta", "Knight", "Demo character tag for Black Clover storefront"),
        AnimeCharacter("ch_hk_1", "haikyuu", "Shoyo Hinata", "Spiker", "Demo character tag for Haikyuu storefront"),
        AnimeCharacter("ch_blk_1", "blue_lock", "Yoichi Isagi", "Striker", "Demo character tag for Blue Lock storefront"),
        AnimeCharacter("ch_ft_1", "fairy_tail", "Natsu Dragneel", "Mage", "Demo character tag for Fairy Tail storefront"),
        AnimeCharacter("ch_fma_1", "fullmetal_alchemist", "Edward Elric", "Alchemist", "Demo character tag for FMA storefront"),
        AnimeCharacter("ch_sao_1", "sword_art_online", "Kirito", "Swordsman", "Demo character tag for SAO storefront"),
        AnimeCharacter("ch_tr_1", "tokyo_revengers", "Mikey", "Leader", "Demo character tag for Tokyo Revengers storefront"),
        AnimeCharacter("ch_jojo_1", "jojo", "Jotaro Kujo", "Lead", "Demo character tag for JoJo storefront"),
        AnimeCharacter("ch_fr_1", "frieren", "Frieren", "Mage", "Demo character tag for Frieren storefront"),
        AnimeCharacter("ch_vs_1", "vinland_saga", "Thorfinn", "Warrior", "Demo character tag for Vinland Saga storefront")
    )

    /**
     * Series-linked demo merchandise so EVERY ONE of the 25 anime series stores
     * immediately renders stocked, filterable products alongside the 36 original items.
     */
    val seriesProducts: List<Product> = listOf(
        Product(
            id = "av_ser_nar_01", name = "Shinobi Legacy Action Figure (Demo)", sku = "AV-NAR-01",
            categoryId = "action_figures", seriesId = "naruto", series = "Naruto",
            characterName = "Naruto Uzumaki", brand = "AnimeVerse Studio", edition = "Collector",
            productType = "Action Figure",
            description = "Fictional demo concept articulated action figure with energy-effect stand and interchangeable hands. Original placeholder art used.",
            imageKey = "img_ser_naruto", priceCents = 7999, salePriceCents = 6499, stock = 18,
            rating = 4.9, reviewCount = 214, featured = true, trending = true, bestSeller = true,
            tags = listOf("naruto", "action figure", "demo"), variantOptions = listOf("Standard", "Deluxe Effect Base")
        ),
        Product(
            id = "av_ser_nar_02", name = "Crimson Cloud Oversized Hoodie (Demo)", sku = "AV-NAR-02",
            categoryId = "anime_hoodies", seriesId = "naruto", series = "Naruto",
            characterName = "Itachi Uchiha", brand = "Konoha Street Demo", edition = "Limited",
            productType = "Hoodie",
            description = "480gsm heavy fleece oversized hoodie inspired by dark shinobi aesthetics. Clearly labeled demo product with original graphic placeholder.",
            imageKey = "img_tile_hoodies", priceCents = 8999, salePriceCents = 4999, stock = 24,
            rating = 4.8, reviewCount = 856, featured = true, trending = true, bestSeller = true, limitedEdition = true,
            tags = listOf("naruto", "hoodie", "streetwear", "demo"), variantOptions = listOf("M", "L", "XL")
        ),
        Product(
            id = "av_ser_nar_03", name = "Hidden Leaf Metal Wall Scroll (Demo)", sku = "AV-NAR-03",
            categoryId = "anime_posters", seriesId = "naruto", series = "Naruto",
            characterName = "Kakashi Hatake", brand = "PrintForge Demo", edition = "Standard",
            productType = "Poster",
            description = "Archival matte poster print sized A2 with anodized hanging rods. Fictional demo showcase listing.",
            imageKey = "img_tile_posters", priceCents = 2499, salePriceCents = 1899, stock = 31,
            rating = 4.8, reviewCount = 142, newArrival = true,
            tags = listOf("naruto", "poster", "wall scroll"), variantOptions = listOf("A2 Print", "Framed Black")
        ),
        Product(
            id = "av_ser_op_01", name = "Grand Line Manga Box Vol. 1–3 (Demo)", sku = "AV-OP-01",
            categoryId = "manga_books", seriesId = "one_piece", series = "One Piece",
            characterName = "Monkey D. Luffy", brand = "Verse Press Demo", edition = "Collector",
            productType = "Manga Box Set",
            description = "Hardcover slipcase demo bundle celebrating ocean adventure manga with bonus art booklet.",
            imageKey = "img_cat_manga", priceCents = 3999, salePriceCents = 2999, stock = 27,
            rating = 4.9, reviewCount = 2100, featured = true, bestSeller = true,
            tags = listOf("one piece", "manga", "box set"), variantOptions = listOf("English Vol. 1-3", "Hardcover Slipcase")
        ),
        Product(
            id = "av_ser_op_02", name = "Three-Sword Ronin Battle Statue (Demo)", sku = "AV-OP-02",
            categoryId = "anime_statues", seriesId = "one_piece", series = "One Piece",
            characterName = "Roronoa Zoro", brand = "SculptLab Demo", edition = "Limited",
            productType = "Collector Statue",
            description = "Dramatic battle-pose polystone statue concept with removable wave-effect plinth.",
            imageKey = "img_cat_statues", priceCents = 16900, salePriceCents = 13900, stock = 6,
            rating = 4.9, reviewCount = 318, limitedEdition = true, trending = true,
            tags = listOf("one piece", "statue", "zoro"), variantOptions = listOf("Standard Statue", "LED Base")
        ),
        Product(
            id = "av_ser_db_01", name = "Ultra Aura Collector Figure (Demo)", sku = "AV-DB-01",
            categoryId = "action_figures", seriesId = "dragon_ball", series = "Dragon Ball",
            characterName = "Goku", brand = "AnimeVerse Studio", edition = "Collector",
            productType = "Action Figure",
            description = "Hyper-dynamic energy-aura figure concept featuring translucent display base and matte sculpt.",
            imageKey = "img_cat_action_figures", priceCents = 9999, salePriceCents = 7999, stock = 15,
            rating = 4.9, reviewCount = 1200, featured = true, bestSeller = true, trending = true,
            tags = listOf("dragon ball", "figure", "goku"), variantOptions = listOf("Standard Edition", "Silver Aura Base")
        ),
        Product(
            id = "av_ser_ds_01", name = "Flame Blade Foil Art Poster (Demo)", sku = "AV-DS-01",
            categoryId = "anime_posters", seriesId = "demon_slayer", series = "Demon Slayer",
            characterName = "Tanjiro Kamado", brand = "PrintForge Demo", edition = "Standard",
            productType = "Poster",
            description = "300gsm holographic foil poster concept showcasing sweeping ember motion lines.",
            imageKey = "img_ser_demon_slayer", priceCents = 1999, salePriceCents = 1499, stock = 42,
            rating = 4.8, reviewCount = 742, featured = true, trending = true, newArrival = true,
            tags = listOf("demon slayer", "poster", "foil"), variantOptions = listOf("Unframed A2", "Matte Black Frame")
        ),
        Product(
            id = "av_ser_ds_02", name = "Slayer Checkered Haori Cloak (Demo)", sku = "AV-DS-02",
            categoryId = "cosplay_accessories", seriesId = "demon_slayer", series = "Demon Slayer",
            characterName = "Nezuko Kamado", brand = "CosplayForge Demo", edition = "Standard",
            productType = "Cosplay Cloak",
            description = "Lightweight breathable cosplay jacket concept built for conventions or daily layering.",
            imageKey = "img_cat_cosplay", priceCents = 5900, stock = 19,
            rating = 4.8, reviewCount = 184, bestSeller = true,
            tags = listOf("demon slayer", "cosplay", "haori"), variantOptions = listOf("S/M", "L/XL")
        ),
        Product(
            id = "av_ser_jjk_01", name = "Limitless Domain Graphic Tee (Demo)", sku = "AV-JJK-01",
            categoryId = "anime_tshirts", seriesId = "jujutsu_kaisen", series = "Jujutsu Kaisen",
            characterName = "Satoru Gojo", brand = "Shibuya Threads Demo", edition = "Standard",
            productType = "Graphic T-Shirt",
            description = "Boxy 240gsm streetwear t-shirt concept with electric-blue ink back graphic.",
            imageKey = "img_ser_jujutsu_kaisen", priceCents = 3800, salePriceCents = 2900, stock = 28,
            rating = 4.9, reviewCount = 412, trending = true, newArrival = true,
            tags = listOf("jujutsu kaisen", "t-shirt", "gojo"), variantOptions = listOf("S", "M", "L", "XL")
        ),
        Product(
            id = "av_ser_aot_01", name = "Regiment Collector's Box Set (Demo)", sku = "AV-AOT-01",
            categoryId = "anime_collectibles", seriesId = "attack_on_titan", series = "Attack on Titan",
            characterName = "Levi Ackerman", brand = "VaultX Demo", edition = "Limited",
            productType = "Collector Bundle",
            description = "Limited edition demo collector's set (500 units) with display print, enamel badge, and hardcover guide.",
            imageKey = "img_ser_attack_on_titan", priceCents = 19900, salePriceCents = 15900, stock = 4,
            rating = 4.9, reviewCount = 528, featured = true, limitedEdition = true, bestSeller = true,
            tags = listOf("attack on titan", "limited", "collector set"), variantOptions = listOf("Numbered Collector Box")
        ),
        Product(
            id = "av_ser_sl_01", name = "Shadow Monarch LED Desk Lamp (Demo)", sku = "AV-SL-01",
            categoryId = "home_lifestyle", seriesId = "solo_leveling", series = "Solo Leveling",
            characterName = "Sung Jinwoo", brand = "LuminaGeo Demo", edition = "Exclusive",
            productType = "LED Lamp",
            description = "Edge-lit acrylic room lamp concept glowing electric blue and neon violet with USB-C base.",
            imageKey = "img_cat_home_decor", priceCents = 6400, salePriceCents = 4900, stock = 12,
            rating = 4.9, reviewCount = 301, featured = true, trending = true, newArrival = true,
            tags = listOf("solo leveling", "lamp", "led", "decor"), variantOptions = listOf("Electric Blue", "Neon Violet")
        ),
        Product(
            id = "av_ser_bl_01", name = "Soul Reaper Oversized Zip Hoodie (Demo)", sku = "AV-BL-01",
            categoryId = "anime_hoodies", seriesId = "bleach", series = "Bleach",
            characterName = "Ichigo Kurosaki", brand = "AnimeVerse Studio", edition = "Standard",
            productType = "Hoodie",
            description = "Minimalist monochrome heavy zip hoodie concept with subtle embroidered emblem.",
            imageKey = "img_ser_bleach", priceCents = 8200, stock = 16,
            rating = 4.8, reviewCount = 195, bestSeller = true,
            tags = listOf("bleach", "hoodie", "streetwear"), variantOptions = listOf("M", "L", "XL")
        ),
        Product(
            id = "av_ser_mha_01", name = "Hero Academy Chibi Mini Set (Demo)", sku = "AV-MHA-01",
            categoryId = "anime_figures", seriesId = "my_hero_academia", series = "My Hero Academia",
            characterName = "Izuku Midoriya", brand = "SculptLab Demo", edition = "Standard",
            productType = "Chibi Figure",
            description = "Expressive desk-size chibi vinyl mini figure trio concept.",
            imageKey = "img_feat_mha", priceCents = 4800, stock = 22,
            rating = 4.7, reviewCount = 158, newArrival = true,
            tags = listOf("my hero academia", "chibi", "mini figure"), variantOptions = listOf("3-Pack Set")
        ),
        Product(
            id = "av_ser_dn_01", name = "Noir Detective Manga Omnibus (Demo)", sku = "AV-DN-01",
            categoryId = "manga_books", seriesId = "death_note", series = "Death Note",
            characterName = "L Lawliet", brand = "Verse Press Demo", edition = "Collector",
            productType = "Manga Omnibus",
            description = "Foil-stamped collector hardcover omnibus concept with ribbon bookmark.",
            imageKey = "img_cat_manga", priceCents = 5400, stock = 14,
            rating = 4.9, reviewCount = 264, featured = false,
            tags = listOf("death note", "manga", "omnibus"), variantOptions = listOf("Black Edition")
        ),
        Product(
            id = "av_ser_tg_01", name = "Obsidian Half-Mask Cosplay Prop (Demo)", sku = "AV-TG-01",
            categoryId = "cosplay_accessories", seriesId = "tokyo_ghoul", series = "Tokyo Ghoul",
            characterName = "Ken Kaneki", brand = "CosplayForge Demo", edition = "Standard",
            productType = "Cosplay Mask",
            description = "Adjustable matte sculpted mask concept with cushioned lining for photo shoots.",
            imageKey = "img_cat_cosplay", priceCents = 4200, stock = 11,
            rating = 4.7, reviewCount = 129,
            tags = listOf("tokyo ghoul", "cosplay", "mask"), variantOptions = listOf("Matte Black")
        ),
        Product(
            id = "av_ser_hxh_01", name = "License Card & Pin Collector Kit (Demo)", sku = "AV-HXH-01",
            categoryId = "anime_collectibles", seriesId = "hunter_x_hunter", series = "Hunter x Hunter",
            characterName = "Killua Zoldyck", brand = "VaultX Demo", edition = "Collector",
            productType = "Trading Cards",
            description = "Sealed holographic foil trading card booster kit with hard-enamel pin set.",
            imageKey = "img_cat_accessories", priceCents = 3400, stock = 29,
            rating = 4.9, reviewCount = 176, trending = true,
            tags = listOf("hunter x hunter", "collectibles", "cards"), variantOptions = listOf("Card + Pin Box")
        ),
        Product(
            id = "av_ser_csm_01", name = "Revved-Up Punk Graphic Tee (Demo)", sku = "AV-CSM-01",
            categoryId = "anime_tshirts", seriesId = "chainsaw_man", series = "Chainsaw Man",
            characterName = "Denji", brand = "Shibuya Threads Demo", edition = "Limited",
            productType = "Graphic T-Shirt",
            description = "Acid-washed heavyweight punk streetwear tee concept with bold typography.",
            imageKey = "img_tile_tshirts", priceCents = 3900, salePriceCents = 3200, stock = 20,
            rating = 4.8, reviewCount = 247, trending = true, newArrival = true,
            tags = listOf("chainsaw man", "t-shirt", "graphic"), variantOptions = listOf("S", "M", "L", "XL")
        ),
        Product(
            id = "av_ser_sxf_01", name = "Cozy Spy-Ops Ceramic Mug & Throw (Demo)", sku = "AV-SXF-01",
            categoryId = "home_lifestyle", seriesId = "spy_x_family", series = "Spy x Family",
            characterName = "Anya Forger", brand = "LuminaGeo Demo", edition = "Standard",
            productType = "Room Decor",
            description = "Playful stoneware mug and jacquard knit throw demo gift bundle.",
            imageKey = "img_tile_home_decor", priceCents = 4400, stock = 25,
            rating = 4.8, reviewCount = 163, newArrival = true,
            tags = listOf("spy x family", "mug", "home decor"), variantOptions = listOf("Gift Set")
        ),
        Product(
            id = "av_ser_opm_01", name = "One-Shot Poseable Action Figure (Demo)", sku = "AV-OPM-01",
            categoryId = "action_figures", seriesId = "one_punch_man", series = "One Punch Man",
            characterName = "Saitama", brand = "AnimeVerse Studio", edition = "Standard",
            productType = "Action Figure",
            description = "Poseable 16cm figure concept with wired cape and comical alternate faceplate.",
            imageKey = "img_tile_action_figures", priceCents = 6800, stock = 14,
            rating = 4.7, reviewCount = 112,
            tags = listOf("one punch man", "action figure"), variantOptions = listOf("Standard Box")
        ),
        Product(
            id = "av_ser_bc_01", name = "Arcane Grimoire Enamel Keychain (Demo)", sku = "AV-BC-01",
            categoryId = "keychains", seriesId = "black_clover", series = "Black Clover",
            characterName = "Asta", brand = "VaultX Demo", edition = "Standard",
            productType = "Keychain",
            description = "Satin black-nickel emblem keychain with translucent violet enamel fill.",
            imageKey = "img_tile_accessories", priceCents = 1800, stock = 47,
            rating = 4.7, reviewCount = 91,
            tags = listOf("black clover", "keychain", "enamel"), variantOptions = listOf("Single Charm", "Duo Pack")
        ),
        Product(
            id = "av_ser_hk_01", name = "Court Ace Athletic Hoodie (Demo)", sku = "AV-HK-01",
            categoryId = "anime_hoodies", seriesId = "haikyuu", series = "Haikyuu",
            characterName = "Shoyo Hinata", brand = "CourtStyle Demo", edition = "Standard",
            productType = "Hoodie",
            description = "Athletic-weight pullover hoodie inspired by volleyball club uniforms.",
            imageKey = "img_tile_hoodies", priceCents = 7200, stock = 21,
            rating = 4.8, reviewCount = 154,
            tags = listOf("haikyuu", "hoodie", "sports"), variantOptions = listOf("S", "M", "L", "XL")
        ),
        Product(
            id = "av_ser_blk_01", name = "Striker Ego XL Gaming Desk Mat (Demo)", sku = "AV-BLK-01",
            categoryId = "anime_accessories", seriesId = "blue_lock", series = "Blue Lock",
            characterName = "Yoichi Isagi", brand = "GearSync Demo", edition = "Standard",
            productType = "Desk Mat",
            description = "900×400mm micro-woven gaming mousepad concept with stitched electric-blue border.",
            imageKey = "img_cat_posters", priceCents = 3400, salePriceCents = 2700, stock = 33,
            rating = 4.9, reviewCount = 205, trending = true, newArrival = true,
            tags = listOf("blue lock", "gaming", "desk mat"), variantOptions = listOf("XL 900×400mm")
        ),
        Product(
            id = "av_ser_ft_01", name = "Guild Crest Collector Keychain Pack (Demo)", sku = "AV-FT-01",
            categoryId = "keychains", seriesId = "fairy_tail", series = "Fairy Tail",
            characterName = "Natsu Dragneel", brand = "VaultX Demo", edition = "Standard",
            productType = "Keychain Set",
            description = "Set of three durable metal bag charms inspired by fantasy guild crests.",
            imageKey = "img_cat_accessories", priceCents = 2600, stock = 30,
            rating = 4.7, reviewCount = 89,
            tags = listOf("fairy tail", "keychain", "fantasy"), variantOptions = listOf("3-Pack")
        ),
        Product(
            id = "av_ser_fma_01", name = "Alchemist Hardcover Guide Set (Demo)", sku = "AV-FMA-01",
            categoryId = "manga_books", seriesId = "fullmetal_alchemist", series = "Fullmetal Alchemist",
            characterName = "Edward Elric", brand = "Verse Press Demo", edition = "Collector",
            productType = "Manga Set",
            description = "Archival leatherette hardcover edition demo featuring gilded emblem spine.",
            imageKey = "img_cat_manga", priceCents = 6400, stock = 10,
            rating = 5.0, reviewCount = 224, bestSeller = true,
            tags = listOf("fullmetal alchemist", "manga", "hardcover"), variantOptions = listOf("Collector Vol. 1-2")
        ),
        Product(
            id = "av_ser_sao_01", name = "Virtual Realm Desk Pad & Cap (Demo)", sku = "AV-SAO-01",
            categoryId = "anime_accessories", seriesId = "sword_art_online", series = "Sword Art Online",
            characterName = "Kirito", brand = "GearSync Demo", edition = "Standard",
            productType = "Gaming Accessory",
            description = "Matched cyan-accent desk mat and embroidered twill cap demo bundle.",
            imageKey = "img_cat_home_decor", priceCents = 4900, stock = 17,
            rating = 4.7, reviewCount = 119,
            tags = listOf("sword art online", "gaming", "desk mat"), variantOptions = listOf("Bundle Pack")
        ),
        Product(
            id = "av_ser_tr_01", name = "Tokyo Street Embroidered Cap (Demo)", sku = "AV-TR-01",
            categoryId = "anime_accessories", seriesId = "tokyo_revengers", series = "Tokyo Revengers",
            characterName = "Mikey", brand = "Shibuya Threads Demo", edition = "Standard",
            productType = "Cap",
            description = "Structured matte black snapback with 3D puffed embroidery.",
            imageKey = "img_cat_clothing", priceCents = 2900, stock = 23,
            rating = 4.7, reviewCount = 102,
            tags = listOf("tokyo revengers", "cap", "streetwear"), variantOptions = listOf("One Size")
        ),
        Product(
            id = "av_ser_jojo_01", name = "Avant-Garde Pose Art Poster Set (Demo)", sku = "AV-JOJO-01",
            categoryId = "anime_posters", seriesId = "jojo", series = "JoJo's Bizarre Adventure",
            characterName = "Jotaro Kujo", brand = "PrintForge Demo", edition = "Limited",
            productType = "Poster Set",
            description = "Vibrant color-blocked triptych art prints on heavy satin museum stock.",
            imageKey = "img_cat_posters", priceCents = 4400, stock = 13,
            rating = 4.9, reviewCount = 187, limitedEdition = true,
            tags = listOf("jojo", "poster", "art print"), variantOptions = listOf("3-Print Set")
        ),
        Product(
            id = "av_ser_fr_01", name = "Starlight Journey Artbook (Demo)", sku = "AV-FR-01",
            categoryId = "manga_books", seriesId = "frieren", series = "Frieren",
            characterName = "Frieren", brand = "Verse Press Demo", edition = "Pre-Order",
            productType = "Artbook",
            description = "Upcoming 220-page linen-bound fantasy art anthology demo. Reserve preview copy.",
            imageKey = "img_cat_manga", priceCents = 5800, stock = 0,
            rating = 5.0, reviewCount = 134, featured = true, upcoming = true, newArrival = true,
            tags = listOf("frieren", "artbook", "pre-order"), variantOptions = listOf("Standard Hardcover")
        ),
        Product(
            id = "av_ser_vs_01", name = "Northern Saga Deluxe Omnibus (Demo)", sku = "AV-VS-01",
            categoryId = "manga_books", seriesId = "vinland_saga", series = "Vinland Saga",
            characterName = "Thorfinn", brand = "Verse Press Demo", edition = "Collector",
            productType = "Manga Omnibus",
            description = "Oversized 600-page sewn hardcover demo volume printed on warm cream paper.",
            imageKey = "img_cat_statues", priceCents = 4900, stock = 15,
            rating = 4.9, reviewCount = 191, bestSeller = true,
            tags = listOf("vinland saga", "manga", "omnibus"), variantOptions = listOf("Deluxe Hardcover")
        )
    )
}
