package com.example.data

import com.example.data.model.Channel

object SeedChannels {
    private val curatedBaseChannels: List<Channel> = listOf(
        Channel(
            id = "ch_rudaw_tv",
            channelNumber = 1,
            name = "Rudaw TV",
            category = "Kürtçe TV",
            streamUrl = "https://live.rudaw.net/hls/rudaw-tv/master.m3u8",
            logoUrl = "https://i.imgur.com/Zo3IWOn.png",
            programTitle = "Canlı Haber Yayını • HD",
            badgeColorHex = 0xFFE1262D,
            isLive = true
        ),
        Channel(
            id = "ch_kurdsat_hd",
            channelNumber = 2,
            name = "Kurdsat HD",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/KURDSAT_HD/HLS/KURDSAT_HD.m3u8",
            streamUrls = listOf(
                "https://hlspackager.akamaized.net/live/DB/KURDSAT_HD/HLS/KURDSAT_HD.m3u8",
                "https://hlspackager.akamaized.net/live/DB/KURDSAT_HD/HLS/KURDSAT_HD-avc1_2500000=10002,mp4a_128000=20000.m3u8"
            ),
            logoUrl = "https://i.imgur.com/UAbSwYA.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF9B51E0,
            isLive = true
        ),
        Channel(
            id = "ch_kurdsat_news",
            channelNumber = 3,
            name = "Kurdsat News",
            category = "Haber",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/KURDSAT_NEWS/HLS/KURDSAT_NEWS.m3u8",
            logoUrl = "https://i.imgur.com/F3XRwkt.png",
            programTitle = "Canlı Haber Akışı • HD",
            badgeColorHex = 0xFF2D9CDB,
            isLive = true
        ),
        Channel(
            id = "ch_channel8",
            channelNumber = 4,
            name = "Channel 8",
            category = "Kürtçe TV",
            streamUrl = "https://live.channel8.com/Channel8-Kurdish/tracks-v4a1/mono.m3u8",
            streamUrls = listOf(
                "https://live.channel8.com/Channel8-Kurdish/tracks-v4a1/mono.m3u8",
                "https://live.channel8.com/Channel8-Kurdish/index.m3u8"
            ),
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/4/40/Channel8corp.png/960px-Channel8corp.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFF2C14E,
            isLive = true
        ),
        Channel(
            id = "ch_zarok_tv",
            channelNumber = 5,
            name = "Zarok TV",
            category = "Çocuk",
            streamUrl = "https://zindisorani.zaroktv.com.tr/hls/0/stream.m3u8",
            logoUrl = "https://i.imgur.com/o0eevnb.png",
            programTitle = "Çocuk ve Animasyon • Canlı",
            badgeColorHex = 0xFF1F9D55,
            isLive = true
        ),
        Channel(
            id = "ch_zagros_24",
            channelNumber = 6,
            name = "Zagros 24",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/ZAGROS_24/HLS/ZAGROS_24.m3u8",
            logoUrl = "https://i.imgur.com/9Mspf32.png",
            programTitle = "Canlı Haber & Yayın • HD",
            badgeColorHex = 0xFFE55934,
            isLive = true
        ),
        Channel(
            id = "ch_nu_tv",
            channelNumber = 7,
            name = "Nuce TV",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/NU_TV/HLS/NU_TV.m3u8",
            logoUrl = "https://yt3.googleusercontent.com/aOl6PGN84oiR4j0oaQh3_DV7Kb4pj6LrGLI1T3BlHmf-OCYZ1mj_KCNejmSrRi_eRMNHGqcONNk=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Canlı Haber & Yayın • HD",
            badgeColorHex = 0xFF00A896,
            isLive = true
        ),
        Channel(
            id = "ch_ava_tv",
            channelNumber = 8,
            name = "AVA TV",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/AVA_TV/HLS/AVA_TV.m3u8",
            logoUrl = "https://github.com/user-attachments/assets/a9259f18-b9f2-4aa0-86f0-8fba1f343e69",
            programTitle = "Canlı Eğlence & Kültür • HD",
            badgeColorHex = 0xFF3A86FF,
            isLive = true
        ),
        Channel(
            id = "ch_bangawaz_tv",
            channelNumber = 9,
            name = "Bangawaz TV",
            category = "Kürtçe TV",
            streamUrl = "http://bangawaztv.ddns.net:40/live/bangawaztv/playlist.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/bangawaz.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF2EC4B6,
            isLive = true
        ),
        Channel(
            id = "ch_welat_tv",
            channelNumber = 10,
            name = "Welat TV",
            category = "Kürtçe TV",
            streamUrl = "http://stream.welattv.net:1935/welat/tv/playlist.m3u8",
            streamUrls = listOf(
                "http://stream.welattv.net:1935/welat/tv/playlist.m3u8",
                "https://stream.badinan.xyz/welat/tv/playlist.m3u8"
            ),
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/wellat.jpg",
            programTitle = "Canlı Yayın • 1080p",
            badgeColorHex = 0xFF0077B6,
            isLive = true
        ),
        Channel(
            id = "ch_payam_tv",
            channelNumber = 11,
            name = "Payam TV",
            category = "Kürtçe TV",
            streamUrl = "https://media2.streambrothers.com:1936/8218/8218/playlist.m3u8",
            logoUrl = "https://i.imgur.com/qySEibb.png",
            programTitle = "Canlı Haber & Yayın • HD",
            badgeColorHex = 0xFF6A4C93,
            isLive = true
        ),
        Channel(
            id = "ch_gk_kurdistan",
            channelNumber = 12,
            name = "GK Kurdistan",
            category = "Kürtçe TV",
            streamUrl = "https://live.host247.net/gk/gksat/chunklist_w1044399986.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/GKkurdistan.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF1D7874,
            isLive = true
        ),
        Channel(
            id = "ch_k24",
            channelNumber = 13,
            name = "Kurdistan 24",
            category = "Haber",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/K24/HLS/K24.m3u8",
            streamUrls = listOf(
                "https://hlspackager.akamaized.net/live/DB/K24/HLS/K24.m3u8",
                "https://hlspackager.akamaized.net/live/DB/K24/HLS/K24-avc1_2500000=10002,mp4a_128000=20000.m3u8"
            ),
            logoUrl = "https://i.imgur.com/9QWs2ms.png",
            programTitle = "Canlı Haber Akışı • HD",
            badgeColorHex = 0xFF2B6CB0,
            isLive = true
        ),
        Channel(
            id = "ch_rojhelat_tv",
            channelNumber = 14,
            name = "Rojhelat TV",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/ROJHELAT/HLS/ROJHELAT-avc1_2500000=10002,mp4a_128000=20000.m3u8",
            logoUrl = "https://yt3.googleusercontent.com/ytc/AIdro_kFAv0PRT_ggsPStwMe4eT-z8_Jr4zPCbAiTORIrAF8fw=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFD62828,
            isLive = true
        ),
        Channel(
            id = "ch_kurd_channel",
            channelNumber = 15,
            name = "Kurd Channel",
            category = "Kürtçe TV",
            streamUrl = "https://kurdchhls.wns.live/hls/stream.m3u8",
            logoUrl = "https://i.imgur.com/xPwzad9.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF2A9D8F,
            isLive = true
        ),
        Channel(
            id = "ch_sterk_tv",
            channelNumber = 16,
            name = "Stêrk TV",
            category = "Kürtçe TV",
            streamUrl = "https://zindi.sterk.tv/live/sterk.m3u8",
            logoUrl = "https://i.imgur.com/bIheNAI.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFE63946,
            isLive = true
        ),
        Channel(
            id = "ch_stv_oremar",
            channelNumber = 17,
            name = "STV Oremar",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/STERK_TV/HLS/STERK_TV.m3u8",
            streamUrls = listOf(
                "https://hlspackager.akamaized.net/live/DB/STERK_TV/HLS/STERK_TV.m3u8",
                "https://zindi.sterk.tv/live/sterk.m3u8",
                "https://lbgo.bozztv.com/ssh101/live/stv-oremar/playlist.m3u8"
            ),
            logoUrl = "https://i.imgur.com/bIheNAI.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFE63946,
            isLive = true
        ),
        Channel(
            id = "ch_komala_tv",
            channelNumber = 17,
            name = "Komala TV",
            category = "Kürtçe TV",
            streamUrl = "https://komhls.wns.live/hls/stream.m3u8",
            logoUrl = "https://i.imgur.com/D6KBLB8.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFC1121F,
            isLive = true
        ),
        Channel(
            id = "ch_afra_film",
            channelNumber = 18,
            name = "Afra Film",
            category = "Sinema & Dizi",
            streamUrl = "https://afrafhls.wns.live/hls/stream.m3u8",
            logoUrl = "https://fatv.live/logo/afrafilm.jpg",
            programTitle = "Sinema & Eğlence • Canlı",
            badgeColorHex = 0xFF7209B7,
            isLive = true
        ),
        Channel(
            id = "ch_cafe_film",
            channelNumber = 19,
            name = "Cafe Film",
            category = "Sinema & Dizi",
            streamUrl = "https://cafefhls.wns.live/hls/stream.m3u8",
            logoUrl = "https://fatv.live/logo/cafefilm.jpg",
            programTitle = "Sinema & Film • Canlı",
            badgeColorHex = 0xFFB5179E,
            isLive = true
        ),
        Channel(
            id = "ch_trt_kurdi",
            channelNumber = 20,
            name = "TRT Kurdî",
            category = "Kürtçe TV",
            streamUrl = "https://tv-trtkurdi.medya.trt.com.tr/master_720.m3u8",
            streamUrls = listOf(
                "https://tv-trtkurdi.medya.trt.com.tr/master_720.m3u8",
                "https://tv-trtkurdi.medya.trt.com.tr/master.m3u8"
            ),
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/79/TRT_Kurd%C3%AE_logo.svg/960px-TRT_Kurd%C3%AE_logo.svg.png",
            programTitle = "Canlı Yayın • 720p",
            badgeColorHex = 0xFF0077B6,
            isLive = true
        ),
        Channel(
            id = "ch_hormzyar_tv",
            channelNumber = 21,
            name = "Hormzyar TV",
            category = "Kürtçe TV",
            streamUrl = "http://avrstream.com:1935/live/HormzyarHD/playlist.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HORMZYAR.png",
            programTitle = "Canlı Yayın • 1080p",
            badgeColorHex = 0xFF457B9D,
            isLive = true
        ),
        Channel(
            id = "ch_animal_box",
            channelNumber = 22,
            name = "Animal Box",
            category = "Belgesel & Genel",
            streamUrl = "https://183.giatvcdn.com/giatv/giatv-animalbox/animalbox/playlist.m3u8",
            logoUrl = "https://i.postimg.cc/PqqP92dr/0615623a-95a4-41cb-b757-12ac88a49764.png",
            programTitle = "Doğa & Belgesel • Canlı",
            badgeColorHex = 0xFF38B000,
            isLive = true
        ),
        Channel(
            id = "ch_znar_tv",
            channelNumber = 23,
            name = "Znar TV",
            category = "Kürtçe TV",
            streamUrl = "https://183.giatvcdn.com/giatv/giatv-znartv/znartv/playlist.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/znar.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFF77F00,
            isLive = true
        ),
        Channel(
            id = "ch_avar_tv",
            channelNumber = 24,
            name = "Avar TV",
            category = "Kürtçe TV",
            streamUrl = "http://avrstream.com:1935/live/AvarTv/playlist.m3u8",
            logoUrl = "https://i.imgur.com/JazFBkW.jpeg",
            programTitle = "Canlı Yayın • 1080p",
            badgeColorHex = 0xFF0096C7,
            isLive = true
        ),
        Channel(
            id = "ch_halabja_tv",
            channelNumber = 25,
            name = "Halabja TV",
            category = "Kürtçe TV",
            streamUrl = "http://halabjatv.ddns.net:40/live/halabjatv/playlist.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/halabja.png",
            programTitle = "Canlı Yayın • 720p",
            badgeColorHex = 0xFF52B788,
            isLive = true
        ),
        Channel(
            id = "ch_afarin_tv",
            channelNumber = 26,
            name = "Afarin TV",
            category = "Çocuk",
            streamUrl = "http://afarintv.flashmediacast.com:1935/afarinTV/livestream/playlist.m3u8",
            streamUrls = listOf(
                "http://afarintv.flashmediacast.com:1935/afarinTV/livestream/playlist.m3u8",
                "http://afarintv2.flashmediacast.com:1935/afarinTV/livestream/playlist.m3u8"
            ),
            logoUrl = "https://i.imgur.com/6MnXD7g.png",
            programTitle = "Çocuk & Aile • 1080p",
            badgeColorHex = 0xFFFFB703,
            isLive = true
        ),
        Channel(
            id = "ch_imk_hd",
            channelNumber = 27,
            name = "IMK HD",
            category = "Kürtçe TV",
            streamUrl = "http://imkhd.ddns.net:1935/live/imkhd/playlist.m3u8",
            logoUrl = "https://yt3.googleusercontent.com/koPZ321EitYFa3saq6o-JvqIQBLI490ype_7MVCSeN3U1zkCfy4D10jI8vLaTftdNAU4U1mTb3w=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF219EBC,
            isLive = true
        ),
        Channel(
            id = "ch_sada_hd",
            channelNumber = 28,
            name = "Sada HD",
            category = "Kur'an & Din",
            streamUrl = "http://sada-hd.ddns.net:40/live/sadatv/index.m3u8?checkedby:Halabja88",
            logoUrl = "https://yt3.googleusercontent.com/N6vR9xHTVOpj24YFgz1TLDMn3ecTrNNwpC8HhtqPl4l8LGqCEJILwyI1sO8eiRcmxTPK1aEZbg=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Eğitim & Aile • HD",
            badgeColorHex = 0xFF4ECDC4,
            isLive = true
        ),
        Channel(
            id = "ch_iraqia_kurdish",
            channelNumber = 29,
            name = "Al Iraqia Kurdish",
            category = "Kürtçe TV",
            streamUrl = "https://imn-live.esite-lab.com/hls/iraqia-kurdish.m3u8",
            logoUrl = "https://gateway.esite-lab.com/file-storage/api/v1/public/uploads/2025/3/8/7a8a2548d8e5850e87066d2e573796189.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF1B9AAA,
            isLive = true
        ),
        Channel(
            id = "ch_derin_tv",
            channelNumber = 30,
            name = "Derin TV",
            category = "Kürtçe TV",
            streamUrl = "http://baskhd.ddns.net:40/live/Derin/index.m3u8?checkedby:Halabja88",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/derin.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF7F5AF0,
            isLive = true
        ),
        Channel(
            id = "ch_parwarda_tv",
            channelNumber = 31,
            name = "Parwarda TV",
            category = "Kürtçe TV",
            streamUrl = "https://183.giatvcdn.com/giatv/giatv-parwardasuli/parwardasuli/playlist.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/parwerda.png",
            programTitle = "Eğitim • Canlı HD",
            badgeColorHex = 0xFF2CB67D,
            isLive = true
        ),
        Channel(
            id = "ch_super_tv",
            channelNumber = 32,
            name = "Super TV",
            category = "Kürtçe TV",
            streamUrl = "https://super.krd/live/tv.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/super-tv.png",
            programTitle = "Eğlence • Canlı HD",
            badgeColorHex = 0xFFEF476F,
            isLive = true
        ),
        Channel(
            id = "ch_mix_kurdy",
            channelNumber = 33,
            name = "Mix Kurdy",
            category = "Kürtçe TV",
            streamUrl = "http://avrstream.com:1935/live/Mix-kurdy/playlist.m3u8",
            logoUrl = "https://i.imgur.com/WHeH5i7.png",
            programTitle = "Aile & Eğlence • 1080p",
            badgeColorHex = 0xFFFF6B6B,
            isLive = true
        ),
        Channel(
            id = "ch_mmn_show",
            channelNumber = 34,
            name = "MMN Show",
            category = "Kürtçe TV",
            streamUrl = "http://mmn.mypsx.net:1935/live/mmnhddshow/playlist.m3u8",
            logoUrl = "https://yt3.googleusercontent.com/ytc/AIdro_k2pfIL7kMlhsiJV-EyKB2nYM1oDMQwQEsFYG9r3KEv4A=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Şov & Eğlence • HD",
            badgeColorHex = 0xFF8338EC,
            isLive = true
        ),
        Channel(
            id = "ch_mmn_movies",
            channelNumber = 35,
            name = "MMN Movies",
            category = "Sinema & Dizi",
            streamUrl = "http://mmn.mypsx.net:1935/live/mmnhdmovies/playlist.m3u8",
            logoUrl = "https://yt3.googleusercontent.com/ytc/AIdro_k2pfIL7kMlhsiJV-EyKB2nYM1oDMQwQEsFYG9r3KEv4A=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Sinema • Canlı HD",
            badgeColorHex = 0xFFFF006E,
            isLive = true
        ),
        Channel(
            id = "ch_mmn_doc",
            channelNumber = 36,
            name = "MMN Documentary",
            category = "Belgesel & Genel",
            streamUrl = "http://mmn.mypsx.net:1935/live/mmnhddocumentary/playlist.m3u8",
            logoUrl = "https://yt3.googleusercontent.com/ytc/AIdro_k2pfIL7kMlhsiJV-EyKB2nYM1oDMQwQEsFYG9r3KEv4A=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Belgesel • Canlı HD",
            badgeColorHex = 0xFF3A86FF,
            isLive = true
        ),
        Channel(
            id = "ch_garyan_tv",
            channelNumber = 37,
            name = "Garyan TV",
            category = "Kürtçe TV",
            streamUrl = "https://183.giatvcdn.com/giatv/giatv-halabja88garyan/halabja88garyan/playlist.m3u8",
            logoUrl = "https://rashaba.com/assets/images/ch_logo/garyan_media_v1.webp",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF06D6A0,
            isLive = true
        ),
        Channel(
            id = "ch_walla_tv",
            channelNumber = 38,
            name = "Wala TV",
            category = "Kürtçe TV",
            streamUrl = "https://cdn.karwan.tv/wallatv/index.m3u8",
            logoUrl = "https://yt3.googleusercontent.com/ytc/AIdro_lMJv8BC0vorTISeyjka7VAUmjbdXX7mLb-1Ybr32P0rA=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF118AB2,
            isLive = true
        ),
        Channel(
            id = "ch_wala_quran",
            channelNumber = 39,
            name = "Wala Quran",
            category = "Kur'an & Din",
            streamUrl = "https://cdn.karwan.tv/WALAQURAN/index.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/WALAFM.jpg",
            programTitle = "Kur'an-ı Kerim • Canlı HD",
            badgeColorHex = 0xFF073B4C,
            isLive = true
        ),
        Channel(
            id = "ch_gewher_sport",
            channelNumber = 40,
            name = "Gewher Sport",
            category = "Spor",
            streamUrl = "https://cdn.karwan.tv/gewher-sport/tracks-v1a1/mono.m3u8",
            streamUrls = listOf(
                "https://cdn.karwan.tv/gewher-sport/tracks-v1a1/mono.m3u8",
                "https://iptv-link.short.gy/Gewher_Sport.m3u8"
            ),
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/Gewher%20SportHD.jpg",
            programTitle = "Spor • Canlı HD",
            badgeColorHex = 0xFF198754,
            isLive = true
        ),
        Channel(
            id = "ch_rojava_tv",
            channelNumber = 41,
            name = "Rojava TV",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/ROJAVA_HD/HLS/ROJAVA_HD-avc1_2500000=10002,mp4a_128000=20000.m3u8",
            logoUrl = "https://i.imgur.com/42noysO.png",
            programTitle = "Canlı Haber & Yayın • 1080p",
            badgeColorHex = 0xFFDC3545,
            isLive = true
        ),
        Channel(
            id = "ch_cira_tv",
            channelNumber = 42,
            name = "Çira TV",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/CIRA_TV/HLS/CIRA_TV.m3u8",
            streamUrls = listOf(
                "https://hlspackager.akamaized.net/live/DB/CIRA_TV/HLS/CIRA_TV.m3u8",
                "https://hlspackager.akamaized.net/live/DB/CIRA_TV/HLS/CIRA_TV-avc1_2500000=10002,mp4a_128000=20000.m3u8"
            ),
            logoUrl = "https://i.imgur.com/YFnmSLW.png",
            programTitle = "Kültür & Tarih • Canlı HD",
            badgeColorHex = 0xFFE09F3E,
            isLive = true
        ),
        Channel(
            id = "ch_world_hd_232",
            channelNumber = 43,
            name = "World HD (232)",
            category = "Belgesel & Genel",
            streamUrl = "http://185.57.68.33:8091/232/tracks-v1a1/index.m3u8",
            logoUrl = null,
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF3D5A80,
            isLive = true
        ),
        Channel(
            id = "ch_gewher_tv",
            channelNumber = 44,
            name = "Gewher TV",
            category = "Kürtçe TV",
            streamUrl = "https://iptv-link.short.gy/Gewher.m3u8",
            streamUrls = listOf(
                "https://iptv-link.short.gy/Gewher.m3u8",
                "https://cdn.karwan.tv/gewher-tv/index.m3u8"
            ),
            logoUrl = "https://yt3.googleusercontent.com/NxtuERkrUQZUGN9LonfXrLU8-L_MP6TJPXhYH8c32si7YVqhoCArxR2hackzbpPrzmP2291D0g=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFEE6C4D,
            isLive = true
        ),
        Channel(
            id = "ch_waar_tv",
            channelNumber = 45,
            name = "Waar TV",
            category = "Kürtçe TV",
            streamUrl = "https://live.kwikmotion.com/waarmedialive/waarmedia.smil/waarmediapublish/waarmedia_source/chunks.m3u8",
            streamUrls = listOf(
                "https://live.kwikmotion.com/waarmedialive/waarmedia.smil/waarmediapublish/waarmedia_source/chunks.m3u8",
                "https://live.kwikmotion.com/waarmedialive/waarmedia.smil/playlist.m3u8"
            ),
            logoUrl = "https://i.imgur.com/rK0y02d.png",
            programTitle = "Canlı Yayın • 1080p",
            badgeColorHex = 0xFF4361EE,
            isLive = true
        ),
        Channel(
            id = "ch_niroj_tv",
            channelNumber = 46,
            name = "Niroj TV",
            category = "Kürtçe TV",
            streamUrl = "https://cdn.karwan.tv/niroj-tv/tracks-v1a1/mono.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/niroj.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFF72585,
            isLive = true
        ),
        Channel(
            id = "ch_ashti_tv",
            channelNumber = 47,
            name = "Ashti TV",
            category = "Kürtçe TV",
            streamUrl = "http://avrstream.com:1935/live/AshtiTV/playlist.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/ashtifamily.jpg",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF4CC9F0,
            isLive = true
        ),
        Channel(
            id = "ch_radyo_telekom_tv",
            channelNumber = 48,
            name = "RadyoTelekom TV",
            category = "Kürtçe TV",
            streamUrl = "https://ip100.radyotelekomtv.com:3324/stream/play.m3u8",
            logoUrl = null,
            programTitle = "Canlı Yayın",
            badgeColorHex = 0xFF560BAD,
            isLive = true
        ),
        Channel(
            id = "ch_med_muzik",
            channelNumber = 49,
            name = "Med Muzik",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/MED_MUSIC/HLS/MED_MUSIC.m3u8",
            streamUrls = listOf(
                "https://hlspackager.akamaized.net/live/DB/MED_MUSIC/HLS/MED_MUSIC.m3u8",
                "http://54.36.110.140/live3/live3.m3u8"
            ),
            logoUrl = "https://i.imgur.com/gtUFmCD.png",
            programTitle = "Müzik • Canlı 1080p",
            badgeColorHex = 0xFFE63946,
            isLive = true
        ),
        Channel(
            id = "ch_nrt_sport",
            channelNumber = 50,
            name = "NRT Sport",
            category = "Spor",
            streamUrl = "https://halabja88.short.gy/nrts",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/nrt-sport.png",
            programTitle = "Spor • Canlı",
            badgeColorHex = 0xFF00B4D8,
            isLive = true
        ),
        // Verified working channels from KURDISTAN IPTV.m3u
        Channel(
            id = "ch_kirkuk_tv",
            channelNumber = 51,
            name = "Kirkuk TV HD",
            category = "Kürtçe TV",
            streamUrl = "https://live.kirkuklive.live/hls/stream/index.m3u8",
            logoUrl = "https://i.imgur.com/SPslJS4.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFE1262D,
            isLive = true
        ),
        Channel(
            id = "ch_shar_tv",
            channelNumber = 52,
            name = "Shar TV HD",
            category = "Kürtçe TV",
            streamUrl = "http://avrstream.com:1935/live/SHARTV/playlist.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/shartv.jpg",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF1F9D55,
            isLive = true
        ),
        Channel(
            id = "ch_euro_kurd_tv",
            channelNumber = 53,
            name = "Euro Kurd TV",
            category = "Kürtçe TV",
            streamUrl = "http://baskhd.ddns.net:40/live/Eurokurd/index.m3u8",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF2D9CDB,
            isLive = true
        ),
        Channel(
            id = "ch_gk_plus_tv",
            channelNumber = 54,
            name = "GK+ TV HD",
            category = "Kürtçe TV",
            streamUrl = "https://live.host247.net/gk/gkplus/playlist.m3u8",
            logoUrl = "https://i.imgur.com/wOzNvyd.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF1D7874,
            isLive = true
        ),
        Channel(
            id = "ch_peshang_tv",
            channelNumber = 55,
            name = "Peshang TV HD",
            category = "Kürtçe TV",
            streamUrl = "https://stream.forcaroo.com/stream/hls/desktop.m3u8",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF9B51E0,
            isLive = true
        ),
        Channel(
            id = "ch_ava_family_tv",
            channelNumber = 56,
            name = "AVA Family TV",
            category = "Kürtçe TV",
            streamUrl = "https://familyhls.avatv.live/hls/stream.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/ava.png",
            programTitle = "Aile & Eğlence • HD",
            badgeColorHex = 0xFF3A86FF,
            isLive = true
        ),
        Channel(
            id = "ch_4kurd_tv",
            channelNumber = 57,
            name = "4Kurd TV HD",
            category = "Kürtçe TV",
            streamUrl = "https://4kuhls.persiana.live/hls/stream.m3u8",
            logoUrl = "https://www.lyngsat.com/logo/tv/num/4kurd-fr.png",
            programTitle = "Müzik & Eğlence • HD",
            badgeColorHex = 0xFFE55934,
            isLive = true
        ),
        Channel(
            id = "ch_alternative_sharay_tv",
            channelNumber = 58,
            name = "Alternative Sharay TV",
            category = "Kürtçe TV",
            streamUrl = "https://hlspackager.akamaized.net/live/DB/ALTERNATIVE_SHORAI_TV/HLS/ALTERNATIVE_SHORAI_TV-avc1_1500000=10001.m3u8",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF00A896,
            isLive = true
        ),
        Channel(
            id = "ch_jin_tv",
            channelNumber = 59,
            name = "Jin TV HD",
            category = "Kürtçe TV",
            streamUrl = "https://live.jintv.org/medialive/jintv.m3u8",
            logoUrl = "https://i.imgur.com/37ajg2j.png",
            programTitle = "Kültür & Yaşam • HD",
            badgeColorHex = 0xFFF72585,
            isLive = true
        ),
        Channel(
            id = "ch_rehber_tv",
            channelNumber = 60,
            name = "Rehber TV HD",
            category = "Kürtçe TV",
            streamUrl = "https://cdn4.yayin.com.tr/rehbertv/tracks-v1a1/mono.m3u8",
            logoUrl = "https://i.imgur.com/fpkaw78.png",
            programTitle = "Aile & Kültür • HD",
            badgeColorHex = 0xFF2EC4B6,
            isLive = true
        ),
        Channel(
            id = "ch_zarok_tv_kurmanji",
            channelNumber = 61,
            name = "Zarok TV Kurmanji",
            category = "Çocuk",
            streamUrl = "https://zindikurmanci.zaroktv.com.tr/hls/stream.m3u8",
            logoUrl = "https://i.imgur.com/o0eevnb.png",
            programTitle = "Çocuk ve Animasyon • Canlı",
            badgeColorHex = 0xFF1F9D55,
            isLive = true
        ),
        Channel(
            id = "ch_gewher_kids_tv",
            channelNumber = 62,
            name = "Gewher Kids TV",
            category = "Çocuk",
            streamUrl = "https://cdn.karwan.tv/gewher-kids/index.m3u8",
            streamUrls = listOf(
                "https://cdn.karwan.tv/gewher-kids/index.m3u8",
                "https://iptv-link.short.gy/Gewher_Kids.m3u8"
            ),
            logoUrl = "https://yt3.googleusercontent.com/NxtuERkrUQZUGN9LonfXrLU8-L_MP6TJPXhYH8c32si7YVqhoCArxR2hackzbpPrzmP2291D0g=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Çocuk • Canlı HD",
            badgeColorHex = 0xFFF2C14E,
            isLive = true
        ),
        Channel(
            id = "ch_kidco_tv",
            channelNumber = 63,
            name = "Kidco TV HD",
            category = "Çocuk",
            streamUrl = "http://avrstream.com:1935/live/kidcohd/playlist.m3u8",
            logoUrl = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTnl0kTpRXq-bNthc_HKrIuZuEyCngHjL4XWd9zaovSSQ&s=10",
            programTitle = "Çocuk • Canlı HD",
            badgeColorHex = 0xFFFFB703,
            isLive = true
        ),
        Channel(
            id = "ch_zoomoo_tv",
            channelNumber = 64,
            name = "Zoomoo TV HD",
            category = "Çocuk",
            streamUrl = "https://zoomoo-samsungau.amagi.tv/playlist.m3u8",
            logoUrl = "https://i.imgur.com/ciTJrnl.png",
            programTitle = "Çocuk & Doğa • HD",
            badgeColorHex = 0xFF38B000,
            isLive = true
        ),
        Channel(
            id = "ch_ryan_and_friends",
            channelNumber = 65,
            name = "Ryan and Friends TV",
            category = "Çocuk",
            streamUrl = "https://ryanandfriends-samsungau.amagi.tv/playlist.m3u8",
            logoUrl = "https://i.imgur.com/jcIprmt.png",
            programTitle = "Çocuk • Canlı HD",
            badgeColorHex = 0xFF4CC9F0,
            isLive = true
        ),
        Channel(
            id = "ch_abc_kids_tv",
            channelNumber = 66,
            name = "ABC Kids TV",
            category = "Çocuk",
            streamUrl = "https://c.mjh.nz/abc-kids.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/0/05/ABC_Kids_%282020%29.png",
            programTitle = "Çocuk • Canlı HD",
            badgeColorHex = 0xFF219EBC,
            isLive = true
        ),
        Channel(
            id = "ch_baby_shark_tv",
            channelNumber = 67,
            name = "Baby Shark TV",
            category = "Çocuk",
            streamUrl = "https://c0c65b821b3542c3a4dca92702f59944.mediatailor.us-east-1.amazonaws.com/v1/master/04fd913bb278d8775298c26fdca9d9841f37601f/RakutenTV-eu_BabySharkTV/playlist.m3u8",
            logoUrl = "https://i.imgur.com/SbBKr8L.png",
            programTitle = "Çocuk • Canlı HD",
            badgeColorHex = 0xFF00B4D8,
            isLive = true
        ),
        Channel(
            id = "ch_maraya_kids_tv",
            channelNumber = 68,
            name = "Maraya Kids TV",
            category = "Çocuk",
            streamUrl = "https://live.kwikmotion.com/smckidslive/tjkids1.smil/smckidspublish/tjkids1_source/chunks.m3u8",
            logoUrl = "https://shahid.mbc.net/mediaObject/d089a559-4f41-4def-a786-f98fcfbf0464?height=auto&width=288&croppingPoint=&version=1&type=png",
            programTitle = "Çocuk • Canlı HD",
            badgeColorHex = 0xFF52B788,
            isLive = true
        ),
        Channel(
            id = "ch_academy_amozhgari",
            channelNumber = 69,
            name = "Academy Amozhgari TV",
            category = "Kur'an & Din",
            streamUrl = "https://app-live.org/live/a267c1b3/index.m3u8",
            logoUrl = "https://i.imgur.com/sseqFsO.png",
            programTitle = "Eğitim • Canlı HD",
            badgeColorHex = 0xFF6A4C93,
            isLive = true
        ),
        Channel(
            id = "ch_imk_quran_tv",
            channelNumber = 70,
            name = "IMK Quran TV",
            category = "Kur'an & Din",
            streamUrl = "http://avrstream.com:1935/live/IMKQURANHD/playlist.m3u8",
            logoUrl = "https://yt3.googleusercontent.com/koPZ321EitYFa3saq6o-JvqIQBLI490ype_7MVCSeN3U1zkCfy4D10jI8vLaTftdNAU4U1mTb3w=s900-c-k-c0x00ffffff-no-rj",
            programTitle = "Kur'an-ı Kerim • HD",
            badgeColorHex = 0xFF073B4C,
            isLive = true
        ),
        Channel(
            id = "ch_mihrab_fm",
            channelNumber = 71,
            name = "Mihrab FM HD",
            category = "Kur'an & Din",
            streamUrl = "http://bblserver.ddns.net:1935/live/mihrabfm/playlist.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/mihrab.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF1B9AAA,
            isLive = true
        ),
        Channel(
            id = "ch_rawshan_tv",
            channelNumber = 72,
            name = "Rawshan TV HD",
            category = "Kürtçe TV",
            streamUrl = "http://rawshan.ddns.net:1935/live/rawshantv/playlist.m3u8",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF4ECDC4,
            isLive = true
        ),
        Channel(
            id = "ch_ksa_quran_radio",
            channelNumber = 73,
            name = "KSA Quran Radio",
            category = "Kur'an & Din",
            streamUrl = "https://live.kwikmotion.com/sbrksaquranradiolive/srpksaquranradio/playlist.m3u8",
            logoUrl = "https://i.imgur.com/lNifBER.png",
            programTitle = "Kur'an-ı Kerim • Canlı",
            badgeColorHex = 0xFF2CB67D,
            isLive = true
        ),
        Channel(
            id = "ch_zaytoun_sport_tv",
            channelNumber = 74,
            name = "Zaytoun Sport TV",
            category = "Spor",
            streamUrl = "https://barham.short.gy/zvgsport.m3u8",
            logoUrl = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowSportHD.png",
            programTitle = "Spor • Canlı HD",
            badgeColorHex = 0xFF198754,
            isLive = true
        ),
        Channel(
            id = "ch_qatar_tv_hd",
            channelNumber = 75,
            name = "Qatar TV HD",
            category = "Arapça TV",
            streamUrl = "https://qatartv.akamaized.net/hls/live/20000609/qtv1/master.m3u8",
            logoUrl = "https://i.imgur.com/N5RB4sp.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF7209B7,
            isLive = true
        ),
        Channel(
            id = "ch_qatar_tv_2",
            channelNumber = 76,
            name = "Qatar TV 2",
            category = "Arapça TV",
            streamUrl = "https://qatartv.akamaized.net/hls/live/20000611/qtv2/master.m3u8",
            logoUrl = "https://i.imgur.com/iWJxDUm.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFB5179E,
            isLive = true
        ),
        Channel(
            id = "ch_watan_tv_hd",
            channelNumber = 77,
            name = "Watan TV HD",
            category = "Arapça TV",
            streamUrl = "https://rp.tactivemedia.com/watantv_source/live/playlist.m3u8",
            logoUrl = "https://i.imgur.com/pZyKaUH.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF0077B6,
            isLive = true
        ),
        Channel(
            id = "ch_sharqia_tv",
            channelNumber = 78,
            name = "Sharqia TV",
            category = "Arapça TV",
            streamUrl = "https://5d94523502c2d.streamlock.net/home/mystream/playlist.m3u8",
            logoUrl = "https://i.imgur.com/mJIG5IV.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF457B9D,
            isLive = true
        ),
        Channel(
            id = "ch_alghad_tv",
            channelNumber = 79,
            name = "Alghad TV HD",
            category = "Haber",
            streamUrl = "https://eazyvwqssi.erbvr.com/alghadtv/alghadtv.m3u8",
            logoUrl = "https://i.imgur.com/ga6NXb9.png",
            programTitle = "Canlı Haber • HD",
            badgeColorHex = 0xFF2B6CB0,
            isLive = true
        ),
        Channel(
            id = "ch_sharqia_news",
            channelNumber = 80,
            name = "Sharqia News",
            category = "Haber",
            streamUrl = "https://5d94523502c2d.streamlock.net/alsharqiyalive/mystream/playlist.m3u8",
            logoUrl = "https://i.imgur.com/PeAcXB9.png",
            programTitle = "Canlı Haber • HD",
            badgeColorHex = 0xFFE63946,
            isLive = true
        ),
        Channel(
            id = "ch_al_jazeera",
            channelNumber = 81,
            name = "Al Jazeera",
            category = "Haber",
            streamUrl = "https://live-hls-web-aja2-gcp.thehlive.com/AJA2/index.m3u8",
            logoUrl = "https://dtil.tmsimg.com/assets/s159135_ld_h15_aa.png?lock=720x540",
            programTitle = "Canlı Haber • HD",
            badgeColorHex = 0xFFF77F00,
            isLive = true
        ),
        Channel(
            id = "ch_al_arabia_news",
            channelNumber = 82,
            name = "Al Arabia News",
            category = "Haber",
            streamUrl = "https://live.kwikmotion.com/alaraby1live/alaraby_abr/playlist.m3u8",
            logoUrl = "https://i.imgur.com/YMqWEe4.png",
            programTitle = "Canlı Haber • HD",
            badgeColorHex = 0xFF0096C7,
            isLive = true
        ),
        Channel(
            id = "ch_mbc_1_tv",
            channelNumber = 83,
            name = "MBC 1 TV",
            category = "Arapça TV",
            streamUrl = "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-1/15cf99af5de54063fdabfefe66adc075/index.m3u8",
            logoUrl = "https://i.imgur.com/CiA3plN.png",
            programTitle = "Eğlence & Aile • HD",
            badgeColorHex = 0xFF7F5AF0,
            isLive = true
        ),
        Channel(
            id = "ch_mbc_3_tv",
            channelNumber = 84,
            name = "MBC 3 TV",
            category = "Çocuk",
            streamUrl = "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-3-usa/5d58265a862a476dc7f97694addb5ded/index.m3u8",
            logoUrl = "https://i.imgur.com/PVt8OPN.png",
            programTitle = "Çocuk & Aile • HD",
            badgeColorHex = 0xFFFF006E,
            isLive = true
        ),
        Channel(
            id = "ch_mbc_4_tv",
            channelNumber = 85,
            name = "MBC 4 TV",
            category = "Arapça TV",
            streamUrl = "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-4/24f134f1cd63db9346439e96b86ca6ed/index.m3u8",
            logoUrl = "https://i.imgur.com/BcXASJp.png",
            programTitle = "Dizi & Eğlence • HD",
            badgeColorHex = 0xFF8338EC,
            isLive = true
        ),
        Channel(
            id = "ch_mbc_5_tv",
            channelNumber = 86,
            name = "MBC 5 TV",
            category = "Arapça TV",
            streamUrl = "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-5/ee6b000cee0629411b666ab26cb13e9b/index.m3u8",
            logoUrl = "https://i.imgur.com/fRWaDyF.png",
            programTitle = "Eğlence & Şov • HD",
            badgeColorHex = 0xFF3A86FF,
            isLive = true
        ),
        Channel(
            id = "ch_mbc_drama_tv",
            channelNumber = 87,
            name = "MBC Drama TV",
            category = "Sinema & Dizi",
            streamUrl = "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-drama/2c28a458e2f3253e678b07ac7d13fe71/index.m3u8",
            logoUrl = "https://i.imgur.com/g5PWnqp.png",
            programTitle = "Dizi • Canlı HD",
            badgeColorHex = 0xFFEF476F,
            isLive = true
        ),
        Channel(
            id = "ch_mbc_bollywood_tv",
            channelNumber = 88,
            name = "MBC Bollywood TV",
            category = "Sinema & Dizi",
            streamUrl = "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-bollywood/546eb40d7dcf9a209255dd2496903764/index.m3u8",
            logoUrl = "https://i.imgur.com/TTAGFHG.png",
            programTitle = "Sinema • Canlı HD",
            badgeColorHex = 0xFFFF6B6B,
            isLive = true
        ),
        Channel(
            id = "ch_trt_1_tv",
            channelNumber = 89,
            name = "TRT 1 TV",
            category = "Türkçe TV",
            streamUrl = "https://tv-trt1.medya.trt.com.tr/master.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/85/TRT_1_logo_%282021-%29.svg/960px-TRT_1_logo_%282021-%29.svg.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFFD62828,
            isLive = true
        ),
        Channel(
            id = "ch_trt_haber_tv",
            channelNumber = 90,
            name = "TRT News/Haber TV",
            category = "Haber",
            streamUrl = "https://tv-trthaber.medya.trt.com.tr/master.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/72/TRT_Haber_Eyl%C3%BCl_2020_Logo.svg/960px-TRT_Haber_Eyl%C3%BCl_2020_Logo.svg.png",
            programTitle = "Canlı Haber • HD",
            badgeColorHex = 0xFFC1121F,
            isLive = true
        ),
        Channel(
            id = "ch_trt_music_tv",
            channelNumber = 91,
            name = "TRT Music TV",
            category = "Türkçe TV",
            streamUrl = "https://tv-trtmuzik.medya.trt.com.tr/master.m3u8",
            logoUrl = "https://i.imgur.com/JgUzRH8.png",
            programTitle = "Müzik • Canlı HD",
            badgeColorHex = 0xFF2A9D8F,
            isLive = true
        ),
        Channel(
            id = "ch_trt_arabic_tv",
            channelNumber = 92,
            name = "TRT Arabic TV",
            category = "Arapça TV",
            streamUrl = "https://tv-trtarabi.medya.trt.com.tr/master.m3u8",
            logoUrl = "https://i.imgur.com/dEfI2M9.png",
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = 0xFF118AB2,
            isLive = true
        ),
        Channel(
            id = "ch_sky_news_tv",
            channelNumber = 93,
            name = "Sky News TV",
            category = "Haber",
            streamUrl = "https://stream.skynewsarabia.com/hls/sna.m3u8",
            logoUrl = "https://i.imgur.com/SvjU4h6.png",
            programTitle = "Canlı Haber • HD",
            badgeColorHex = 0xFF4361EE,
            isLive = true
        ),
        Channel(
            id = "ch_action_hollywood_tv",
            channelNumber = 94,
            name = "Action Hollywood TV",
            category = "Sinema & Dizi",
            streamUrl = "https://cdn-apse1-prod.tsv2.amagi.tv/linear/amg01076-lightningintern-actionhollywood-samsungnz/playlist.m3u8",
            logoUrl = "https://papaji.freetvindia.com/media/action_hollywood_movie.png",
            programTitle = "Sinema & Aksiyon • HD",
            badgeColorHex = 0xFFEE6C4D,
            isLive = true
        ),
        Channel(
            id = "ch_netflix_action_hd",
            channelNumber = 95,
            name = "Netflix Action HD",
            category = "Sinema & Dizi",
            streamUrl = "http://vip2.sharkhost.xyz:80/live/9143315182/7352465335/487989.m3u8",
            logoUrl = "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            programTitle = "Sinema & Aksiyon • HD",
            badgeColorHex = 0xFFE50914,
            isLive = true
        ),
        Channel(
            id = "ch_netflix_action_2_hd",
            channelNumber = 96,
            name = "Netflix Action 2 HD",
            category = "Sinema & Dizi",
            streamUrl = "http://vip2.sharkhost.xyz:80/live/9143315182/7352465335/487986.m3u8",
            logoUrl = "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            programTitle = "Sinema & Aksiyon • HD",
            badgeColorHex = 0xFFE50914,
            isLive = true
        ),
        Channel(
            id = "ch_netflix_action_3_hd",
            channelNumber = 97,
            name = "Netflix Action 3 HD",
            category = "Sinema & Dizi",
            streamUrl = "http://vip2.sharkhost.xyz:80/live/9143315182/7352465335/487985.m3u8",
            logoUrl = "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            programTitle = "Sinema & Aksiyon • HD",
            badgeColorHex = 0xFFE50914,
            isLive = true
        ),
        Channel(
            id = "ch_netflix_anime_hd",
            channelNumber = 98,
            name = "Netflix Anime HD",
            category = "Sinema & Dizi",
            streamUrl = "http://vip2.sharkhost.xyz:80/live/9143315182/7352465335/488002.m3u8",
            logoUrl = "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            programTitle = "Anime • Canlı HD",
            badgeColorHex = 0xFFFF006E,
            isLive = true
        ),
        Channel(
            id = "ch_netflix_comedy_hd",
            channelNumber = 99,
            name = "Netflix Comedy HD",
            category = "Sinema & Dizi",
            streamUrl = "http://vip2.sharkhost.xyz:80/live/9143315182/7352465335/487974.m3u8",
            logoUrl = "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            programTitle = "Komedi • Canlı HD",
            badgeColorHex = 0xFFF2C14E,
            isLive = true
        ),
        Channel(
            id = "ch_netflix_drama_1_hd",
            channelNumber = 100,
            name = "Netflix Drama 1 HD",
            category = "Sinema & Dizi",
            streamUrl = "http://vip2.sharkhost.xyz:80/live/9143315182/7352465335/487994.m3u8",
            logoUrl = "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            programTitle = "Drama • Canlı HD",
            badgeColorHex = 0xFF7209B7,
            isLive = true
        ),
        Channel(
            id = "ch_netflix_drama_2_hd",
            channelNumber = 101,
            name = "Netflix Drama 2 HD",
            category = "Sinema & Dizi",
            streamUrl = "http://vip2.sharkhost.xyz:80/live/9143315182/7352465335/487993.m3u8",
            logoUrl = "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            programTitle = "Drama • Canlı HD",
            badgeColorHex = 0xFF9B51E0,
            isLive = true
        ),
        Channel(
            id = "ch_netflix_kids_hd",
            channelNumber = 102,
            name = "Netflix Kids HD",
            category = "Çocuk",
            streamUrl = "http://vip2.sharkhost.xyz:80/live/9143315182/7352465335/487967.m3u8",
            logoUrl = "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            programTitle = "Çocuk • Canlı HD",
            badgeColorHex = 0xFF06D6A0,
            isLive = true
        ),
        Channel(
            id = "ch_iraqia_news",
            channelNumber = 103,
            name = "Iraqia News",
            category = "Haber",
            streamUrl = "https://imn-live.esite-lab.com/hls/iraqia-news.m3u8",
            logoUrl = "https://i.imgur.com/feQTXeZ.jpg",
            programTitle = "Canlı Haber • HD",
            badgeColorHex = 0xFF1B9AAA,
            isLive = true
        ),
        Channel(
            id = "ch_nat_geo_hd",
            channelNumber = 104,
            name = "Nat Geo HD",
            category = "Belgesel & Genel",
            streamUrl = "http://api.353505.xyz:80/live/123/123/528.ts",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/f/fc/Natgeologo.svg/960px-Natgeologo.svg.png",
            programTitle = "Belgesel • Canlı HD",
            badgeColorHex = 0xFFF2C14E,
            isLive = true
        ),
        // Sports channels (Spor)
        Channel(
            id = "ch_sport_5",
            channelNumber = 105,
            name = "Sport 5",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/sport_5/live.livx/playlist.m3u8",
            logoUrl = "https://i.imgur.com/dRVsB89.png",
            programTitle = "Spor • Canlı HD",
            badgeColorHex = 0xFF198754,
            isLive = true
        ),
        Channel(
            id = "ch_sport_5_plus",
            channelNumber = 106,
            name = "Sport 5 Plus",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/sport_5_plus/live.livx/playlist.m3u8",
            logoUrl = "https://i.imgur.com/L3RA9Lv.png",
            programTitle = "Spor • Canlı HD",
            badgeColorHex = 0xFF2CB67D,
            isLive = true
        ),
        Channel(
            id = "ch_sport_5_starz",
            channelNumber = 107,
            name = "Sport 5 Stars",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/sport_5_starz/live.livx/playlist.m3u8",
            logoUrl = "https://i.imgur.com/IQtAKIa.png",
            programTitle = "Spor • Canlı HD",
            badgeColorHex = 0xFF00A896,
            isLive = true
        ),
        Channel(
            id = "ch_sport_5_gold",
            channelNumber = 108,
            name = "Sport 5 Gold",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/sport_5_gold/live.livx/playlist.m3u8",
            logoUrl = "https://i.imgur.com/zFLRfXh.png",
            programTitle = "Spor • Canlı 1080p",
            badgeColorHex = 0xFFF2C14E,
            isLive = true
        ),
        Channel(
            id = "ch_sport_5_live",
            channelNumber = 109,
            name = "Sport 5 Live",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/sport_5_live/live.livx/playlist.m3u8",
            logoUrl = "https://i.imgur.com/0yr3yvd.png",
            programTitle = "Spor • Canlı HD",
            badgeColorHex = 0xFFE1262D,
            isLive = true
        ),
        Channel(
            id = "ch_sport_5_max",
            channelNumber = 110,
            name = "Sport 5 Max",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/sport_5_max/live.livx/playlist.m3u8",
            logoUrl = "https://i.postimg.cc/XNmh01pH/5sport-max-il.png",
            programTitle = "Spor • Canlı HD",
            badgeColorHex = 0xFF2D9CDB,
            isLive = true
        ),
        Channel(
            id = "ch_sport_5_4k",
            channelNumber = 111,
            name = "Sport 5 4K",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/sport_5_4k_avc/live.livx/playlist.m3u8",
            logoUrl = "https://i.imgur.com/Msfhpqd.png",
            programTitle = "Spor • Canlı 4K",
            badgeColorHex = 0xFF9B51E0,
            isLive = true
        ),
        Channel(
            id = "ch_one_1_sport",
            channelNumber = 112,
            name = "ONE 1",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/one_1/live.livx/playlist.m3u8",
            logoUrl = "https://i.imgur.com/hYrP2P0.png",
            programTitle = "Spor • Canlı 1080p",
            badgeColorHex = 0xFFE55934,
            isLive = true
        ),
        Channel(
            id = "ch_one_2_sport",
            channelNumber = 113,
            name = "ONE 2",
            category = "Spor",
            streamUrl = "https://r.il.cdn-redge.media/livehls/oil/freetv/live/one_2/live.livx/playlist.m3u8",
            logoUrl = "https://i.imgur.com/JQLhYEs.png",
            programTitle = "Spor • Canlı HD",
            badgeColorHex = 0xFF3A86FF,
            isLive = true
        )
    )

    val defaultChannels: List<Channel> by lazy {
        M3uParser.organizeChannelsByCategory(
            M3uParser.mergeDuplicateChannels(
                curatedBaseChannels + KrdOnlineChannels.channels + LiveTvMediaChannels.channels + AlwanLiveChannels.channels + BrazilSportsChannels.channels + KardoKurdishChannels.channels,
                startingChannelNumber = 1
            ),
            startingChannelNumber = 1
        )
    }
}
