package lt.vilniustech.gsk.mkdfs_23.rusne.data

import lt.vilniustech.gsk.mkdfs_23.rusne.R

object DefaultContent {
    const val MEDIA = "https://raw.githubusercontent.com/Rusinna/Portfolio/main/src/pictures/"

    const val PROFILE = MEDIA + "profile.png"
    const val ARROW = MEDIA + "Rodykle.svg"
    const val STAR = MEDIA + "Zvaigzde.svg"
    const val SPRITE_HOME = MEDIA + "MobilePlasma1.2.svg"
    const val SPRITE_PROJECT_TOP = MEDIA + "MobilePlasma3.1.svg"
    const val SPRITE_CORNER = MEDIA + "Plasma3.2.svg"
    const val SPRITE_BOTTOM = MEDIA + "Plasma3.3.svg"

    const val PROFILE_ASPECT = 832f / 1248f

    private fun image(name: String) = Media(MEDIA + name, MediaType.IMAGE)
    private fun video(name: String) = Media(MEDIA + name, MediaType.VIDEO)
    private fun level(n: Int, media: Media) = GallerySection(UiText.Res(R.string.level_n, listOf(n)), listOf(media))

    private fun res(id: Int) = UiText.Res(id)
    // Galerijos skyrius su viena nuotrauka; path – kelias aplanke pictures
    private fun screen(titleRes: Int, path: String) =
        GallerySection(UiText.Res(titleRes), listOf(image(path)))

    val cv = listOf(
        CvEntry(
            "edu1", CvSection.EDUCATION, res(R.string.cv_edu_1_title), res(R.string.cv_edu_1_sub),
            period = "2023 – 2027".asUiText(),
        ),
        CvEntry(
            "exp_web", CvSection.EXPERIENCE, res(R.string.cv_exp_web_title), res(R.string.cv_exp_web_sub),
            description = res(R.string.cv_exp_web_desc),
        ),
        CvEntry(
            "exp_camera", CvSection.EXPERIENCE, res(R.string.cv_exp_camera_title), res(R.string.cv_exp_camera_sub),
            period = "2026".asUiText(),
            description = res(R.string.cv_exp_camera_desc),
        ),
        CvEntry(
            "exp_units", CvSection.EXPERIENCE, res(R.string.cv_exp_units_title), res(R.string.cv_exp_units_sub),
            period = "2026".asUiText(),
            description = res(R.string.cv_exp_units_desc),
        ),
        CvEntry(
            "exp_kadras", CvSection.EXPERIENCE, res(R.string.cv_exp_kadras_title), res(R.string.cv_exp_kadras_sub),
            period = "2026".asUiText(),
            description = res(R.string.cv_exp_kadras_desc),
        ),
        CvEntry(
            "exp_motion", CvSection.EXPERIENCE, res(R.string.cv_exp_motion_title), res(R.string.cv_exp_motion_sub),
            description = res(R.string.cv_exp_motion_desc),
        ),
        CvEntry(
            "exp1", CvSection.EXPERIENCE, res(R.string.cv_exp_1_title), res(R.string.cv_exp_1_sub),
            period = "2025".asUiText(),
        ),
        CvEntry(
            "exp2", CvSection.EXPERIENCE, res(R.string.cv_exp_2_title), res(R.string.cv_exp_2_sub),
            period = "2024".asUiText(),
        ),
        CvEntry(
            "exp3", CvSection.EXPERIENCE, res(R.string.cv_exp_3_title), res(R.string.cv_exp_3_sub),
            period = "2023".asUiText(),
        ),
        CvEntry("sk_design", CvSection.SKILLS, res(R.string.cv_skill_design), res(R.string.cv_skill_design_tools)),
        CvEntry("sk_motion", CvSection.SKILLS, res(R.string.cv_skill_motion), res(R.string.cv_skill_motion_tools)),
        CvEntry("sk_3d", CvSection.SKILLS, res(R.string.cv_skill_3d), res(R.string.cv_skill_3d_tools)),
        CvEntry("sk_web", CvSection.SKILLS, res(R.string.cv_skill_web), res(R.string.cv_skill_web_tools)),
        CvEntry("sk_mobile", CvSection.SKILLS, res(R.string.cv_skill_mobile), res(R.string.cv_skill_mobile_tools)),
        CvEntry("lang_lt", CvSection.LANGUAGES, res(R.string.cv_lang_lt), res(R.string.level_native)),
        CvEntry("lang_en", CvSection.LANGUAGES, res(R.string.cv_lang_en), res(R.string.cv_lang_en_level)),
    )

    val projects = listOf(
        Project(
            id = "p3",
            title = UiText.Res(R.string.p3_title),
            shortDesc = UiText.Res(R.string.p3_desc),
            fullDesc = UiText.Res(R.string.p3_full),
            genre = UiText.Res(R.string.genre_puzzle),
            year = "2025",
            levels = "3",
            team = res(R.string.team_team),
            role = res(R.string.role_keeper),
            tools = "Unity (C#), Blender",
            titleImage = MEDIA + "KEEPER.svg",
            titleImageHeight = 56,
            cover = MEDIA + "Keeper_plakatas.png",
            video = MEDIA + "Keeper_filmukas.mp4",
            gallery = listOf(
                GallerySection(
                    UiText.Res(R.string.objects_3d),
                    listOf(video("0001-0125.mp4"), video("0001-0250.mp4"), video("0001-0060.mp4"), video("0001-0240.mp4")),
                ),
                level(1, image("Keeper1.png")),
                level(2, image("Keeper2.png")),
                level(3, image("Keeper3.png")),
            ),
        ),
        Project(
            id = "p2",
            title = UiText.Res(R.string.p2_title),
            shortDesc = UiText.Res(R.string.p2_desc),
            fullDesc = UiText.Res(R.string.p2_full),
            genre = UiText.Res(R.string.genre_puzzle),
            year = "2024",
            levels = "2",
            team = res(R.string.team_solo),
            role = res(R.string.role_prog_design),
            tools = "Unity (C#), Adobe Illustrator",
            titleImage = MEDIA + "TAMSUSIS%20LABIRINTAS.svg",
            cover = MEDIA + "3d2.png",
            video = MEDIA + "Tamsusis_labirintas.mp4",
            gallery = listOf(level(1, image("3d1.png")), level(2, image("3d.png"))),
        ),
        Project(
            id = "p1",
            title = UiText.Res(R.string.p1_title),
            shortDesc = UiText.Res(R.string.p1_desc),
            fullDesc = UiText.Res(R.string.p1_full),
            genre = UiText.Res(R.string.genre_platformer),
            year = "2023",
            levels = "2",
            team = res(R.string.team_solo),
            role = res(R.string.role_prog_design),
            tools = "Unity (C#), Adobe Illustrator",
            titleImage = MEDIA + "PLATFORMINIS%20%C5%BDAIDIMAS.svg",
            cover = MEDIA + "2d2.png",
            video = MEDIA + "2D_platformeris.mp4",
            gallery = listOf(level(1, image("2d1.png")), level(2, image("2d.png"))),
        ),
        // Web projektas – nuotraukos iš svetainės aplanko pictures/kadras
        Project(
            id = "kadras",
            category = ProjectCategory.WEB,
            title = "KADRAS".asUiText(),
            shortDesc = res(R.string.kadras_desc),
            fullDesc = res(R.string.kadras_full),
            genre = "".asUiText(),
            kind = res(R.string.kind_web_platform),
            year = "2026",
            team = res(R.string.team_team),
            role = res(R.string.role_kadras),
            tools = "PHP, MySQL, JavaScript, Figma",
            cover = MEDIA + "kadras/kortele.jpg",
            heroImage = MEDIA + "kadras/pagrindinis.jpg",
            gallery = listOf(
                screen(R.string.gal_home, "kadras/pagrindinis.jpg"),
                screen(R.string.gal_catalog, "kadras/katalogas.jpg"),
                screen(R.string.gal_bundles, "kadras/komplektai.jpg"),
                screen(R.string.gal_item, "kadras/iranga.jpg"),
                screen(R.string.gal_calendar, "kadras/kalendorius.jpg"),
                screen(R.string.gal_order, "kadras/uzsakymas.jpg"),
                screen(R.string.gal_renter, "kadras/nuomininkas.jpg"),
                screen(R.string.gal_owner, "kadras/savininkas.jpg"),
                screen(R.string.gal_new_item, "kadras/nauja_iranga.jpg"),
                screen(R.string.gal_bookings, "kadras/rezervacijos.jpg"),
            ),
        ),
        // Android programėlės – nuotraukos iš svetainės aplankų pictures/cameraapp
        // ir pictures/unitconverter (keli emuliatoriaus ekranai greta)
        Project(
            id = "akimirka",
            category = ProjectCategory.APP,
            title = res(R.string.cam_title),
            shortDesc = res(R.string.cam_desc),
            fullDesc = res(R.string.cam_full),
            genre = "".asUiText(),
            kind = res(R.string.kind_android_app),
            year = "2026",
            team = res(R.string.team_solo),
            role = res(R.string.role_prog_design),
            tools = "Kotlin, Jetpack Compose, CameraX, ML Kit",
            cover = MEDIA + "cameraapp/kortele.jpg",
            heroImage = MEDIA + "cameraapp/pagrindinis.jpg",
            gallery = listOf(
                screen(R.string.gal_adjust, "cameraapp/koregavimas.png"),
                screen(R.string.gal_editor, "cameraapp/redagavimas.png"),
                screen(R.string.gal_photos, "cameraapp/galerija.png"),
            ),
        ),
        Project(
            id = "vienetu-keitiklis",
            category = ProjectCategory.APP,
            title = res(R.string.units_title),
            shortDesc = res(R.string.units_desc),
            fullDesc = res(R.string.units_full),
            genre = "".asUiText(),
            kind = res(R.string.kind_android_app),
            year = "2026",
            team = res(R.string.team_solo),
            role = res(R.string.role_prog_design),
            tools = "Kotlin, Jetpack Compose, Room, DataStore",
            cover = MEDIA + "unitconverter/kortele.jpg",
            heroImage = MEDIA + "unitconverter/pagrindinis.jpg",
            gallery = listOf(
                screen(R.string.gal_converting, "unitconverter/konvertavimas.png"),
                screen(R.string.gal_history, "unitconverter/istorija.png"),
                screen(R.string.gal_settings, "unitconverter/nustatymai.png"),
            ),
        ),
    )
}
