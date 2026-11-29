package com.bigoma.s

// Indimi: Ikirundi (rn), English (en), Français (fr), Kiswahili (sw)

internal object LangX {
    var code = "rn"
}

internal val LANGS: LinkedHashMap<String, String> = linkedMapOf(
    "rn" to "Ikirundi",
    "en" to "English",
    "fr" to "Français",
    "sw" to "Kiswahili"
)

private fun w(rn: String, en: String, fr: String, sw: String): Map<String, String> =
    mapOf("rn" to rn, "en" to en, "fr" to fr, "sw" to sw)

private val S: Map<String, Map<String, String>> = mapOf(
    // Rusange
    "save" to w("Bika", "Save", "Enregistrer", "Hifadhi"),
    "cancel" to w("Hagarika", "Cancel", "Annuler", "Ghairi"),
    "close" to w("Funga", "Close", "Fermer", "Funga"),
    "ok" to w("Sawa", "OK", "OK", "Sawa"),
    "delete" to w("Siba", "Delete", "Supprimer", "Futa"),

    // Akabari n'urutonde rwa More
    "search_hint" to w("Shakisha hano", "Search here", "Rechercher ici", "Tafuta hapa"),
    "explore" to w("Explore", "Explore", "Explorer", "Gundua"),
    "directions" to w("Directions", "Directions", "Itinéraire", "Maelekezo"),
    "more" to w("More", "More", "Plus", "Zaidi"),
    "cameras" to w("Live Cameras", "Live Cameras", "Caméras en direct", "Kamera za moja kwa moja"),
    "saved" to w("Saved Places", "Saved Places", "Lieux enregistrés", "Maeneo yaliyohifadhiwa"),
    "layers" to w("Map Layers", "Map Layers", "Couches de carte", "Tabaka za ramani"),
    "offline" to w("Offline Maps", "Offline Maps", "Cartes hors ligne", "Ramani za nje ya mtandao"),
    "settings" to w("Settings", "Settings", "Paramètres", "Mipangilio"),
    "about" to w("About BIGOMA", "About BIGOMA", "À propos de BIGOMA", "Kuhusu BIGOMA"),
    "feedback" to w("Feedback", "Feedback", "Avis", "Maoni"),
    "sub_saved" to w("Ahantu wabitse", "Places you saved", "Vos lieux enregistrés", "Maeneo uliyohifadhi"),
    "sub_layers" to w("Ikarita isanzwe cangwa Satellite", "Standard map or Satellite", "Carte standard ou satellite", "Ramani ya kawaida au Setilaiti"),
    "sub_offline" to w("Kuramo agace / uduce twakuwe", "Download an area / downloaded areas", "Télécharger une zone / zones téléchargées", "Pakua eneo / maeneo yaliyopakuliwa"),
    "sub_settings" to w("Konti, ijwi, ururimi, uburyo busanzwe", "Account, voice, language, default mode", "Compte, voix, langue, mode par défaut", "Akaunti, sauti, lugha, hali chaguomsingi"),
    "sub_about" to w("Verisiyo n'abatanze amakuru", "Version and data credits", "Version et sources de données", "Toleo na vyanzo vya data"),
    "sub_feedback" to w("Tubwire ivyo wumva", "Tell us what you think", "Dites-nous ce que vous pensez", "Tuambie unachofikiri"),
    "dir_toast" to w(
        "Shakisha ahantu, cangwa ukande igihe kirekire ku ikarita ugire aho ugiye.",
        "Search for a place, or long-press the map to choose a destination.",
        "Recherchez un lieu ou appuyez longuement sur la carte pour choisir une destination.",
        "Tafuta mahali, au bonyeza kwa muda mrefu kwenye ramani kuchagua unakoenda."
    ),
    "cam_on_sub" to w("ON (itwara data nyinshi)", "ON (uses a lot of data)", "ON (consomme beaucoup de données)", "ON (inatumia data nyingi)"),
    "cam_off_sub" to w("OFF", "OFF", "OFF", "OFF"),

    // Saved Places
    "sv_empty" to w(
        "Nta hantu urabika. Egera ikarita ahantu ushaka, hanyuma ukande \"Bika aha\".",
        "No saved places yet. Move the map to a place and tap \"Save here\".",
        "Aucun lieu enregistré. Placez la carte sur un lieu et touchez « Enregistrer ici ».",
        "Hakuna maeneo yaliyohifadhiwa. Sogeza ramani hadi mahali na ubonyeze \"Hifadhi hapa\"."
    ),
    "sv_add" to w("Bika aha", "Save here", "Enregistrer ici", "Hifadhi hapa"),
    "sv_del_one" to w("Siba kimwe", "Remove one", "Supprimer un lieu", "Futa moja"),
    "sv_del_title" to w("Siba ahahe?", "Remove which place?", "Supprimer quel lieu ?", "Futa mahali gani?"),
    "sv_deleted" to w("Hasibwe.", "Removed.", "Supprimé.", "Imefutwa."),
    "sv_saved" to w("Vyabitswe.", "Saved.", "Enregistré.", "Imehifadhiwa."),
    "sv_map_nf" to w("Ikarita ntiraboneka.", "Map not ready.", "Carte non prête.", "Ramani haijawa tayari."),
    "sv_name_hint" to w("Izina ry'ahantu (nk'Iwanje)", "Place name (e.g. Home)", "Nom du lieu (ex. Maison)", "Jina la mahali (mf. Nyumbani)"),
    "sv_here_title" to w("Bika aha hantu", "Save this place", "Enregistrer ce lieu", "Hifadhi mahali hapa"),
    "sv_here_msg" to w("Ahantu hagati y'ikarita ubu.", "The spot at the center of the map.", "L'endroit au centre de la carte.", "Mahali katikati ya ramani."),
    "sv_default" to w("Ahantu", "Place", "Lieu", "Mahali"),

    // Map Layers, Offline, Feedback
    "ly_plain" to w("Ikarita isanzwe", "Standard map", "Carte standard", "Ramani ya kawaida"),
    "ly_sat" to w("Satellite (amashusho yo mu kirere)", "Satellite imagery", "Imagerie satellite", "Picha za setilaiti"),
    "of_download" to w("Kuramo agace kagaragara ubu", "Download the visible area", "Télécharger la zone visible", "Pakua eneo linaloonekana"),
    "of_list" to w("Uduce twakuwe (reba / siba)", "Downloaded areas (view / delete)", "Zones téléchargées (voir / supprimer)", "Maeneo yaliyopakuliwa (tazama / futa)"),
    "fb_hint" to w(
        "Andika ivyo wumva, ikosa ubona, cangwa icifuzo...",
        "Write your thoughts, a problem you saw, or an idea...",
        "Écrivez votre avis, un problème ou une idée...",
        "Andika maoni yako, tatizo ulilona, au wazo..."
    ),
    "fb_msg" to w(
        "Uzohitamwo uburyo bwo kubitwoherereza (WhatsApp, email...).",
        "You will choose how to send it (WhatsApp, email...).",
        "Vous choisirez comment l'envoyer (WhatsApp, e-mail...).",
        "Utachagua jinsi ya kutuma (WhatsApp, barua pepe...)."
    ),
    "fb_send" to w("Ohereza", "Send", "Envoyer", "Tuma"),
    "fb_via" to w("Ohereza ukoresheje", "Send using", "Envoyer avec", "Tuma kwa kutumia"),

    // About
    "ab_body" to w(
        "Bigoma Maps - verisiyo {v}\n\nIkarita ikoreshwa n'abantu bose, ikora offline.\n\nAmakuru y'ikarita: © abagize OpenStreetMap (ODbL).\nAmashusho y'ikarita: OpenFreeMap.\nSatellite: Esri World Imagery.\nGushakisha ahantu: Nominatim na Photon.\nInzira: routing.openstreetmap.de (FOSSGIS).\nAmakamera: Windy.com Webcams.\nPorogaramu y'ikarita: MapLibre.\n\ngithub.com/bigomasss-maker/Bigoma.s",
        "Bigoma Maps - version {v}\n\nA map for everyone, works offline.\n\nMap data: © OpenStreetMap contributors (ODbL).\nMap tiles: OpenFreeMap.\nSatellite: Esri World Imagery.\nPlace search: Nominatim and Photon.\nRouting: routing.openstreetmap.de (FOSSGIS).\nCameras: Windy.com Webcams.\nMap engine: MapLibre.\n\ngithub.com/bigomasss-maker/Bigoma.s",
        "Bigoma Maps - version {v}\n\nUne carte pour tous, fonctionne hors ligne.\n\nDonnées cartographiques : © contributeurs OpenStreetMap (ODbL).\nTuiles : OpenFreeMap.\nSatellite : Esri World Imagery.\nRecherche de lieux : Nominatim et Photon.\nItinéraires : routing.openstreetmap.de (FOSSGIS).\nCaméras : Windy.com Webcams.\nMoteur de carte : MapLibre.\n\ngithub.com/bigomasss-maker/Bigoma.s",
        "Bigoma Maps - toleo {v}\n\nRamani kwa kila mtu, inafanya kazi bila mtandao.\n\nData ya ramani: © wachangiaji wa OpenStreetMap (ODbL).\nPicha za ramani: OpenFreeMap.\nSetilaiti: Esri World Imagery.\nKutafuta mahali: Nominatim na Photon.\nNjia: routing.openstreetmap.de (FOSSGIS).\nKamera: Windy.com Webcams.\nInjini ya ramani: MapLibre.\n\ngithub.com/bigomasss-maker/Bigoma.s"
    ),

    // Ijwi ry'amabwiriza (rikoreshwa na telefone)
    "v_in" to w("Mu metero {d}, ", "In {d} meters, ", "Dans {d} mètres, ", "Baada ya mita {d}, "),
    "v_depart" to w("Tangura urugendo.", "Start your trip.", "Commencez le trajet.", "Anza safari."),
    "v_left" to w("Hindukira ibubamfu.", "Turn left.", "Tournez à gauche.", "Geuka kushoto."),
    "v_right" to w("Hindukira iburyo.", "Turn right.", "Tournez à droite.", "Geuka kulia."),
    "v_slight_left" to w("Hindukira ibubamfu gato.", "Turn slightly left.", "Tournez légèrement à gauche.", "Geuka kushoto kidogo."),
    "v_slight_right" to w("Hindukira iburyo gato.", "Turn slightly right.", "Tournez légèrement à droite.", "Geuka kulia kidogo."),
    "v_sharp_left" to w("Hindukira ibubamfu cane.", "Turn sharply left.", "Tournez fortement à gauche.", "Geuka kushoto kabisa."),
    "v_sharp_right" to w("Hindukira iburyo cane.", "Turn sharply right.", "Tournez fortement à droite.", "Geuka kulia kabisa."),
    "v_straight" to w("Bandanya imbere.", "Continue straight.", "Continuez tout droit.", "Endelea moja kwa moja."),
    "v_uturn" to w("Subira inyuma.", "Make a U-turn.", "Faites demi-tour.", "Geuka urudi nyuma."),
    "v_roundabout" to w("Injira mu kizunguruka.", "Enter the roundabout.", "Entrez dans le rond-point.", "Ingia kwenye mzunguko."),
    "v_arrive" to w("Wageze iyo ugiye.", "You have arrived.", "Vous êtes arrivé.", "Umefika."),
    "v_reroute" to w("Turarondera indi nzira.", "Finding a new route.", "Recalcul de l'itinéraire.", "Natafuta njia mpya."),
    "nav_notif" to w("Urugendo rurakomeje", "Navigation in progress", "Navigation en cours", "Kuelekeza kunaendelea"),
    "tts_missing" to w("Ijwi ry'uru rurimi ntiriri muri telefone. Shiramwo \"Google Text-to-speech\" hanyuma ukuremwo ijwi ry'ururimi (Settings ya telefone > Language > Text-to-speech).", "The voice for this language is not on your phone. Install \"Google Text-to-speech\" and download the language voice (phone Settings > Language > Text-to-speech).", "La voix de cette langue n'est pas sur votre téléphone. Installez « Synthèse vocale Google » et téléchargez la voix (Paramètres > Langue > Synthèse vocale).", "Sauti ya lugha hii haipo kwenye simu. Sakinisha \"Google Text-to-speech\" na upakue sauti ya lugha (Mipangilio ya simu > Lugha > Text-to-speech)."),

    // Cameras
    "cm_show" to w("Erekana amakamera ku ikarita", "Show cameras on the map", "Afficher les caméras sur la carte", "Onyesha kamera kwenye ramani"),
    "cm_info" to w(
        "ON: urabona amakamera ku ikarita, ukande kamwe ukabona ishusho. Itwara data nyinshi.\n\nOFF: ikarita isanzwe, itwara data nke cane.",
        "ON: cameras appear on the map; tap one to see its picture. Uses a lot of data.\n\nOFF: the normal map, uses very little data.",
        "ON : les caméras apparaissent sur la carte ; touchez-en une pour voir l'image. Consomme beaucoup de données.\n\nOFF : carte normale, très peu de données.",
        "ON: kamera zinaonekana kwenye ramani; bonyeza moja kuona picha. Inatumia data nyingi.\n\nOFF: ramani ya kawaida, inatumia data kidogo sana."
    ),
    "cm_net" to w("Amakamera ntiyaboneka (internet?).", "Cameras unavailable (internet?).", "Caméras indisponibles (internet ?).", "Kamera hazipatikani (intaneti?)."),
    "cm_denied" to w("Seriveri y'amakamera ntiyemeye (urufunguzo).", "The camera server refused (key).", "Le serveur de caméras a refusé (clé).", "Seva ya kamera imekataa (ufunguo)."),
    "cm_http" to w("Amakamera ntiyaboneka", "Cameras unavailable", "Caméras indisponibles", "Kamera hazipatikani"),
    "cm_parse" to w("Amakamera ntiyasomwe neza.", "Could not read the cameras.", "Impossible de lire les caméras.", "Imeshindwa kusoma kamera."),
    "cm_name" to w("Kamera", "Camera", "Caméra", "Kamera"),
    "cm_noimg" to w("Nta shusho iraboneka.", "No picture available.", "Aucune image disponible.", "Hakuna picha."),
    "cm_loading" to w("Gukuramo ishusho...", "Loading picture...", "Chargement de l'image...", "Inapakia picha..."),
    "cm_fail" to w("Ishusho ntiyakuwe.", "Could not load the picture.", "Impossible de charger l'image.", "Imeshindwa kupakia picha."),
    "cm_credit" to w("Ishusho: Windy.com", "Image: Windy.com", "Image : Windy.com", "Picha: Windy.com"),

    // Settings
    "s_account_h" to w("KONTI", "ACCOUNT", "COMPTE", "AKAUNTI"),
    "s_name" to w("Izina ryawe", "Your name", "Votre nom", "Jina lako"),
    "s_name_none" to w("Nta zina ryashizweho. Kanda kugira ngo ushireho.", "No name set. Tap to set one.", "Aucun nom défini. Touchez pour en définir un.", "Hakuna jina. Bonyeza kuweka."),
    "s_name_msg" to w("Rizigamwa muri telefone gusa.", "Stored on this phone only.", "Enregistré sur ce téléphone uniquement.", "Linahifadhiwa kwenye simu hii tu."),
    "s_lang_h" to w("URURIMI", "LANGUAGE", "LANGUE", "LUGHA"),
    "s_lang" to w("Ururimi rwa app", "App language", "Langue de l'application", "Lugha ya programu"),
    "s_nav_h" to w("KUYOBORA", "NAVIGATION", "NAVIGATION", "KUELEKEZA"),
    "s_voice" to w("Ijwi mu kuyobora", "Navigation voice", "Voix de navigation", "Sauti ya kuelekeza"),
    "s_voice_sub" to w(
        "Rivuga ico ugiye gukora (rikoreshwa ijwi rya telefone)",
        "Speaks the next action (uses your phone's voice)",
        "Annonce la prochaine action (voix du téléphone)",
        "Inasema hatua inayofuata (sauti ya simu)"
    ),
    "s_voice_test" to w("Gerageza ijwi", "Test the voice", "Tester la voix", "Jaribu sauti"),
    "s_voice_test_sub" to w("Kanda wumve ijwi rya navigation.", "Tap to hear the navigation voice.", "Touchez pour entendre la voix de navigation.", "Bonyeza kusikia sauti ya kuelekeza."),
    "s_music" to w("Umuziki", "Music", "Musique", "Muziki"),
    "s_music_sub" to w("Umuziki uzocurangwa gusa igihe utanguye urugendo.", "Music plays only while you are navigating.", "La musique ne joue que pendant la navigation.", "Muziki unachezwa tu wakati wa kuelekeza."),
    "music_on" to w("Music ON", "Music ON", "Musique ON", "Muziki ON"),
    "music_off" to w("Music OFF", "Music OFF", "Musique OFF", "Muziki OFF"),
    "s_lang_sub" to w("Hitamwo ururimi rwa app", "Choose the app language", "Choisissez la langue", "Chagua lugha ya programu"),
    "s_voice_none" to w("Nta jwi ryashizweho muri app (res/raw/v_left).", "No voice clip in the app yet (res/raw/v_left).", "Aucun clip vocal dans l'application (res/raw/v_left).", "Hakuna klipu ya sauti kwenye programu (res/raw/v_left)."),
    "s_mode" to w("Uburyo busanzwe bwo kugenda", "Default way to travel", "Mode de déplacement par défaut", "Njia chaguomsingi ya kusafiri"),
    "s_off_h" to w("IKARITA YAKUWE (OFFLINE)", "DOWNLOADED MAPS (OFFLINE)", "CARTES TÉLÉCHARGÉES (HORS LIGNE)", "RAMANI ZILIZOPAKULIWA (NJE YA MTANDAO)"),
    "s_off_regions" to w("Uduce twakuwe muri telefone", "Areas downloaded on this phone", "Zones téléchargées sur ce téléphone", "Maeneo yaliyopakuliwa kwenye simu"),
    "s_reading" to w("Gusoma...", "Reading...", "Lecture...", "Inasoma..."),
    "s_off_del" to w("Siba uduce twose twakuwe", "Delete all downloaded areas", "Supprimer toutes les zones", "Futa maeneo yote yaliyopakuliwa"),
    "s_off_del_sub" to w(
        "Bisubiza umwanya muri telefone. Ikarita ntizikora offline kugeza ukuye ahandi.",
        "Frees up space. Maps won't work offline until you download again.",
        "Libère de l'espace. Les cartes ne fonctionneront plus hors ligne avant un nouveau téléchargement.",
        "Inapata nafasi. Ramani hazitafanya kazi nje ya mtandao hadi upakue tena."
    ),
    "s_off_del_t" to w("Gusiba uduce twose?", "Delete all areas?", "Supprimer toutes les zones ?", "Futa maeneo yote?"),
    "s_off_del_m" to w("Ikarita yakuwe yose izasibwa muri telefone.", "All downloaded maps will be removed from this phone.", "Toutes les cartes téléchargées seront supprimées.", "Ramani zote zilizopakuliwa zitafutwa."),
    "s_deleted_all" to w("Byasibwe.", "Deleted.", "Supprimé.", "Imefutwa."),
    "s_del_fail" to w("Ntibishoboye gusibwa", "Could not delete", "Suppression impossible", "Imeshindwa kufuta"),
    "s_none" to w("Nta gace gakuwe.", "No downloaded areas.", "Aucune zone téléchargée.", "Hakuna maeneo yaliyopakuliwa."),
    "s_count" to w("Uduce twakuwe", "Downloaded areas", "Zones téléchargées", "Maeneo yaliyopakuliwa"),
    "s_read_fail" to w("Ntibishoboye gusomwa.", "Could not be read.", "Lecture impossible.", "Imeshindwa kusoma."),
    "s_about_h" to w("IBYEREKEYE", "ABOUT", "À PROPOS", "KUHUSU"),
    "s_about_sub" to w("Verisiyo {v}. Kanda urebe amakuru y'aho ikarita ikomoka.", "Version {v}. Tap to see where the data comes from.", "Version {v}. Touchez pour voir les sources de données.", "Toleo {v}. Bonyeza kuona data inatoka wapi.")
)

internal fun tr(key: String): String {
    val m = S[key] ?: return key
    return m[LangX.code] ?: m["en"] ?: key
}
