package engine.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Sound;

import java.util.HashMap;
import java.util.Map;

public class AudioManager {


    private static AudioManager instance;

    public static AudioManager getInstance() {
        if (instance == null) instance = new AudioManager();
        return instance;
    }

    private AudioManager() {}

    // State
    private float musicVolume = 0.5f;
    private float sfxVolume   = 0.5f;

    private final Map<String, Sound> sounds = new HashMap<>();

    // Settings persistence

    public void load() {
        Preferences prefs = Gdx.app.getPreferences("game_settings");
        musicVolume = prefs.getFloat("musicVolume", 0.5f);
        sfxVolume   = prefs.getFloat("sfxVolume",   0.5f);
    }

    public void save() {
        Preferences prefs = Gdx.app.getPreferences("game_settings");
        prefs.putFloat("musicVolume", musicVolume);
        prefs.putFloat("sfxVolume",   sfxVolume);
        prefs.flush();
    }

    // Volume getters / setters

    public float getMusicVolume() { return musicVolume; }
    public float getSfxVolume()   { return sfxVolume; }

    public void setMusicVolume(float v) { musicVolume = Math.max(0f, Math.min(1f, v)); }
    public void setSfxVolume(float v)   { sfxVolume   = Math.max(0f, Math.min(1f, v)); }

    // Sound management

    public void loadSound(String name, String path) {
        Sound sound = Gdx.audio.newSound(Gdx.files.internal(path));
        sounds.put(name, sound);
    }

    public void playSfx(String name) {
        Sound sound = sounds.get(name);
        if (sound != null) sound.play(sfxVolume);
    }

    public void dispose() {
        for (Sound s : sounds.values()) s.dispose();
        sounds.clear();
    }
}
