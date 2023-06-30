package com.miniontoby.Translator;

import arc.Events;
import arc.util.CommandHandler;
import arc.util.Log;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.gen.Call;
import mindustry.gen.Groups;
import mindustry.gen.Player;
import mindustry.mod.Plugin;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.eclipsesource.json.Json;
import com.eclipsesource.json.JsonArray;

public class Main extends Plugin {
    private final String langregex = "^\\s*(\\w\\w)\\s";
    private final Pattern langpattern = Pattern.compile(langregex);
    private final String USER_AGENT = "Mozilla/5.0";

    @Override
    public void init() {
        Events.on(EventType.PlayerChatEvent.class, (event) -> {
            String tr = translate(event.message);
            if (tr != "" && tr != event.message) Call.sendMessage("Translated: " + tr);
        });

        Log.info("Translator Plugin Loaded!");
        Log.info(translate("Hallo mensen!"));
    }

    public String translate(String text) {
        String translationresult = "";

        // set default language
        String targetlang = "en";
        String translateme = text.trim();

        // try to overwrite with language from translation string:
        Matcher matcher = langpattern.matcher(text);
        if (matcher.find()) {
            targetlang = matcher.group(1).trim();
            translateme = matcher.replaceAll("").trim();
        }

        // encode it as query and generate the URL
        translateme = URLEncoder.encode(translateme, StandardCharsets.UTF_8);

        // use the app url that the chrome translate expansion uses. Please don't abuse this.
        String appUrl = "http://translate.googleapis.com/translate_a/single?client=gtx&sl=auto";
        String translationurl = String.format("%s&tl=%s&dt=t&q=%s", appUrl, targetlang, translateme);

        try {
            URL url = new URL(translationurl);

            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("User-Agent", USER_AGENT);

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) { // success
                BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
                String inputLine;
                StringBuffer apioutput = new StringBuffer();

                while ((inputLine = in.readLine()) != null) {
                    apioutput.append(inputLine);
                }
                in.close();

                // print result
                JsonArray result = Json.parse(apioutput.toString()).asArray();
                // [[["TRANSLATED","ORIGINAL",null,null,1]],null,"orig_lang_code",null,null,null,0.9614571,[],[["orig_lang_code"],null,[0.9614571],["orig_lang_code"]]]
                translationresult = result.get(0).asArray().get(0).asArray().get(0).asString();
            } else {
                Log.info("GET request did not work.");
            }
        } catch (IOException e) {
            Log.info(e);
        }

        return translationresult;
    }


    @Override
    public void registerClientCommands(CommandHandler handler) {
        handler.<Player>register("tr", "<text...>", "Translate any string from and to any language! Usage: [langcode] <text>", (args, player) -> {
            player.sendMessage(translate(String.join(" ", args)));
        });
    }

    @Override
    public void registerServerCommands(CommandHandler handler) {
        handler.register("tr", "<text...>", "Translate any string from and to any language! Usage: [langcode] <text>", (args) -> {
            Log.info(translate(String.join(" ", args)));
        });
    }
}
