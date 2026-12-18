package com.github.zipklenui

import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import com.aliucord.Utils
import com.aliucord.api.SettingsAPI
import com.aliucord.fragments.SettingsPage
import com.aliucord.views.Button
import com.aliucord.views.TextInput
import com.discord.views.CheckedSetting

class PluginSettings(private val settings: SettingsAPI) : SettingsPage() {
    override fun onViewBound(view: View) {
        super.onViewBound(view)
        setActionBarTitle("GenerateRespons")
        val ctx = view.context

        fun input(key: String, hint: String, default: String = "", secret: Boolean = false): TextInput {
            val field = TextInput(ctx, hint, settings.getString(key, default))
            if (secret) field.editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            field.editText.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) = settings.setString(key, s.toString())
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
            addView(field)
            return field
        }

        fun toggle(key: String, title: String, subtitle: String, default: Boolean) {
            val setting = Utils.createCheckedSetting(ctx, CheckedSetting.ViewType.SWITCH, title, subtitle)
            setting.isChecked = settings.getBool(key, default)
            setting.setOnCheckedListener { settings.setBool(key, it) }
            addView(setting)
        }

        addHeader(ctx, "API AI (format OpenAI-compatible)")
        input("apiKey", "API key", secret = true)
        val url = input("apiUrl", "URL chat completions", DEFAULT_URL)
        val model = input("model", "Nama model", DEFAULT_MODEL)

        fun preset(name: String, presetUrl: String, presetModel: String) {
            val button = Button(ctx)
            button.text = "Preset $name"
            button.setOnClickListener {
                url.editText.setText(presetUrl)
                model.editText.setText(presetModel)
                Utils.showToast("Preset $name dipakai, pastikan API key-nya cocok")
            }
            addView(button)
        }
        preset("Gemini", DEFAULT_URL, DEFAULT_MODEL)
        preset("OpenRouter", "https://openrouter.ai/api/v1/chat/completions", "openrouter/auto")
        preset("Groq (isi model sendiri)", "https://api.groq.com/openai/v1/chat/completions", "")

        addHeader(ctx, "Gaya teks")
        input("bahasa", "Bahasa (default: Indonesia)")
        input("panjang", "Panjang (default: 1-3 kalimat)")
        input("customTema", "Deskripsi tema 'custom'")
        input("instruksi", "Instruksi tambahan (opsional)")
        input("temperature", "Temperature (kosongkan = default)")

        addHeader(ctx, "Pengiriman")
        toggle("autoSend", "Langsung kirim", "Kalau mati, hasil cuma terlihat oleh kamu", false)
        toggle("autoCopy", "Salin otomatis saat preview", "Hasil preview masuk clipboard", true)
    }
}
