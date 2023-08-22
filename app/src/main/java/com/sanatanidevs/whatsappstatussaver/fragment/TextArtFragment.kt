package com.sanatanidevs.whatsappstatussaver.fragment

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.sanatanidevs.whatsappstatussaver.R
import com.sanatanidevs.whatsappstatussaver.StylishFont
import com.sanatanidevs.whatsappstatussaver.adapters.recyclerview.TextArtAdapter
import com.sanatanidevs.whatsappstatussaver.databinding.DialogEmojiTextBinding
import com.sanatanidevs.whatsappstatussaver.databinding.FragmentTextArtBinding
import com.sanatanidevs.whatsappstatussaver.utils.MIME_TYPE_TEXT
import com.sanatanidevs.whatsappstatussaver.utils.PreferencesManager


class TextArtFragment : Fragment() {
    private lateinit var binding: FragmentTextArtBinding
    private lateinit var preferencesManager: PreferencesManager
    private var styledText = arrayListOf<String>()
    private var fonts = arrayListOf<StylishFont>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentTextArtBinding.inflate(layoutInflater)
        preferencesManager = PreferencesManager(requireContext())
        binding.textRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        ViewCompat.setNestedScrollingEnabled(binding.textRecyclerView, true)
        addFonts()
        binding.text.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (binding.text.text.toString().isNotEmpty()) {
                    refresh()
                } else {
                    binding.textRecyclerView.adapter = null
                }
            }

        })
        binding.textRecyclerView.addItemDecoration(
            DividerItemDecoration(
                requireContext(),
                LinearLayoutManager.VERTICAL
            )
        )
        binding.emojiButton.setOnClickListener {
            val binding = DialogEmojiTextBinding.inflate(layoutInflater)
            val dialogBuilder = MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_emoji_text_generator)
                .setView(binding.root)
                .setPositiveButton(R.string.dialog_button_generate, null)
                .setNegativeButton(R.string.dialog_button_dismiss, null)
                .create()

            dialogBuilder.show()
            binding.emoji.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    if (binding.emoji.text.toString().isEmpty()) {
                        binding.emoji.error = resources.getString(R.string.error_empty_emoji)
                    } else if (binding.emoji.text.toString().length > 2) {
                        binding.emoji.error =
                            resources.getString(R.string.error_invalid_emoji_input)
                    } else {
                        binding.emoji.error = null
                    }
                }

            })
            binding.text.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    if (binding.text.text.toString().isEmpty()) {
                        binding.text.error = resources.getString(R.string.error_empty_text)
                    } else {
                        binding.text.error = null
                    }
                }

            })
            val buttonGenerate = dialogBuilder.getButton(AlertDialog.BUTTON_POSITIVE)
            buttonGenerate.setOnClickListener {
                if (binding.text.error == null && binding.emoji.error == null && binding.emoji.text.toString()
                        .isNotEmpty() && binding.text.text.toString()
                        .isNotEmpty()
                ) {
                    dialogBuilder.dismiss()
                    showEmojiGeneratedDialog(
                        getValue(
                            binding.text.text.toString(),
                            binding.emoji.text.toString()
                        )
                    )
                } else {
                    Toast.makeText(
                        requireContext(),
                        R.string.snackbar_text_correct_errors,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    private fun showEmojiGeneratedDialog(text: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Emoji Generated")
            .setMessage("Your emojis have been successfully generated.")
            .setPositiveButton("Share") { _, _ ->
                val i = Intent(Intent.ACTION_SEND)
                i.type = MIME_TYPE_TEXT
                i.putExtra(Intent.EXTRA_TEXT, text)
                requireContext().startActivity(i)

            }
            .setNeutralButton(
                "Copy"
            ) { _, _ ->
                (requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(
                    ClipData.newPlainText("", text)
                )
                Toast.makeText(
                    requireContext(),
                    R.string.toast_text_text_copied_to_clipboard,
                    Toast.LENGTH_LONG
                ).show()
            }
            .show()
    }

    private fun addFonts() {
        fonts.add(
            StylishFont(
                getString(R.string.text_art1_small),
                getString(R.string.text_art1_caps),
                getString(R.string.text_art1_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art2_small),
                getString(R.string.text_art2_caps),
                getString(R.string.text_art2_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art3_small),
                getString(R.string.text_art3_caps),
                getString(R.string.text_art3_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art4_small),
                getString(R.string.text_art4_caps),
                getString(R.string.text_art4_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art5_small),
                getString(R.string.text_art5_caps),
                getString(R.string.text_art5_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art6_small),
                getString(R.string.text_art6_caps),
                getString(R.string.text_art6_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art7_small),
                getString(R.string.text_art7_caps),
                getString(R.string.text_art7_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art8_small),
                getString(R.string.text_art8_caps),
                getString(R.string.text_art8_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art9_small),
                getString(R.string.text_art9_caps),
                getString(R.string.text_art9_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art10_small),
                getString(R.string.text_art10_caps),
                getString(R.string.text_art10_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art11_small),
                getString(R.string.text_art11_caps),
                getString(R.string.text_art11_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art12_small),
                getString(R.string.text_art12_caps),
                getString(R.string.text_art12_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art13_small),
                getString(R.string.text_art13_caps),
                getString(R.string.text_art13_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art14_small),
                getString(R.string.text_art14_caps),
                getString(R.string.text_art14_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art15_small),
                getString(R.string.text_art15_caps),
                getString(R.string.text_art15_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art16_small),
                getString(R.string.text_art16_caps),
                getString(R.string.text_art16_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art17_small),
                getString(R.string.text_art17_caps),
                getString(R.string.text_art17_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art18_small),
                getString(R.string.text_art18_caps),
                getString(R.string.text_art18_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art19_small),
                getString(R.string.text_art19_caps),
                getString(R.string.text_art19_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art20_small),
                getString(R.string.text_art20_caps),
                getString(R.string.text_art20_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art21_small),
                getString(R.string.text_art21_caps),
                getString(R.string.text_art21_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art22_small),
                getString(R.string.text_art22_caps),
                getString(R.string.text_art22_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art23_small),
                getString(R.string.text_art23_caps),
                getString(R.string.text_art23_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art24_small),
                getString(R.string.text_art24_caps),
                getString(R.string.text_art24_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art25_small),
                getString(R.string.text_art25_caps),
                getString(R.string.text_art25_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art26_small),
                getString(R.string.text_art26_caps),
                getString(R.string.text_art26_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art27_small),
                getString(R.string.text_art27_caps),
                getString(R.string.text_art27_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art28_small),
                getString(R.string.text_art28_caps),
                getString(R.string.text_art28_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art29_small),
                getString(R.string.text_art29_caps),
                getString(R.string.text_art29_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art30_small),
                getString(R.string.text_art30_caps),
                getString(R.string.text_art30_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art31_small),
                getString(R.string.text_art31_caps),
                getString(R.string.text_art31_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art32_small),
                getString(R.string.text_art32_caps),
                getString(R.string.text_art32_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art33_small),
                getString(R.string.text_art33_caps),
                getString(R.string.text_art33_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art34_small),
                getString(R.string.text_art34_caps),
                getString(R.string.text_art34_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art35_small),
                getString(R.string.text_art35_caps),
                getString(R.string.text_art35_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art36_small),
                getString(R.string.text_art36_caps),
                getString(R.string.text_art36_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art37_small),
                getString(R.string.text_art37_caps),
                getString(R.string.text_art37_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art38_small),
                getString(R.string.text_art38_caps),
                getString(R.string.text_art38_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art39_small),
                getString(R.string.text_art39_caps),
                getString(R.string.text_art39_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art40_small),
                getString(R.string.text_art40_caps),
                getString(R.string.text_art40_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art41_small),
                getString(R.string.text_art41_caps),
                getString(R.string.text_art41_numbers)
            )
        )
        fonts.add(
            StylishFont(
                getString(R.string.text_art42_small),
                getString(R.string.text_art42_caps),
                getString(R.string.text_art42_numbers)
            )
        )


    }

    private fun stylize(text: String, stylishFont: StylishFont): String {
        var temp = ""
        for (char in text) {
            temp += if (char.isLetter() || char.isDigit()) {
                val replacement = if (char.isLetter()) {
                    if (char.isUpperCase()) {
                        stylishFont.capital.split(",")[alphabetToNumber(char)]
                    } else {
                        stylishFont.small.split(",")[alphabetToNumber(char)]
                    }
                } else {
                    stylishFont.numbers.split(",")[char.digitToInt()]
                }
                replacement
            } else {
                char
            }
        }
        return temp
    }

    private fun refresh() {
        styledText.clear()
        for (stylishFont in fonts) {
            styledText.add(stylize(binding.text.text.toString(), stylishFont))
        }
        binding.textRecyclerView.adapter = TextArtAdapter(requireContext(), styledText)
    }

    private fun alphabetToNumber(char: Char): Int = char.uppercaseChar() - 'A'

    fun getValue(input: String, emoji: String): String {
        var text = input
        text = text.replace("a", "A")
        text = text.replace("b", "B")
        text = text.replace("c", "C")
        text = text.replace("d", "D")
        text = text.replace("e", "E")
        text = text.replace("f", "F")
        text = text.replace("g", "G")
        text = text.replace("h", "H")
        text = text.replace("i", "I")
        text = text.replace("j", "J")
        text = text.replace("k", "K")
        text = text.replace("l", "L")
        text = text.replace("m", "M")
        text = text.replace("n", "N")
        text = text.replace("o", "O")
        text = text.replace("p", "P")
        text = text.replace("q", "Q")
        text = text.replace("r", "R")
        text = text.replace("s", "S")
        text = text.replace("t", "T")
        text = text.replace("u", "U")
        text = text.replace("v", "V")
        text = text.replace("w", "W")
        text = text.replace("x", "X")
        text = text.replace("y", "Y")
        text = text.replace("z", "Z")
        text = text.replace(
            "A",
            "❤❤❤❤❤ \n❤                   ❤ \n❤                   ❤ \n❤❤❤❤❤ \n❤                   ❤ \n❤                   ❤ \n❤                   ❤\n\n\n"
        )
        text = text.replace(
            "B",
            "❤❤❤❤ \n❤                 ❤ \n❤                 ❤ \n❤❤❤❤ \n❤                 ❤ \n❤                 ❤ \n❤❤❤❤\n\n\n"
        )
        text = text.replace(
            "C",
            " ❤❤❤❤ \n❤                    ❤ \n❤ \n❤ \n❤ \n❤ \n❤                    ❤ \n     ❤❤❤❤\n\n\n"
        )
        text = text.replace(
            "D",
            "❤❤❤❤ \n❤                  ❤ \n❤                     ❤ \n❤                      ❤ \n❤                     ❤ \n❤                  ❤ \n❤❤❤❤\n\n\n"
        )
        text = text.replace("E", "❤❤❤❤❤ \n❤ \n❤ \n❤❤❤❤❤ \n❤ \n❤ \n❤❤❤❤❤\n\n\n")
        text = text.replace("F", "❤❤❤❤❤ \n❤ \n❤ \n❤❤❤❤ \n❤ \n❤ \n❤\n\n\n")
        text = text.replace(
            "G",
            "     ❤❤❤❤ \n❤                    ❤ \n❤ \n❤     ❤❤❤ \n❤                    ❤ \n❤                    ❤ \n     ❤❤❤❤\n\n\n"
        )
        text = text.replace(
            "H",
            "❤                   ❤ \n❤                   ❤ \n❤                   ❤ \n❤❤❤❤❤ \n❤                    ❤ \n❤                    ❤ \n❤                    ❤\n\n\n"
        )
        text = text.replace(
            "I",
            "❤❤❤❤❤ \n             ❤ \n             ❤ \n             ❤ \n             ❤ \n             ❤ \n❤❤❤❤❤\n\n\n"
        )
        text = text.replace(
            "J",
            "❤❤❤❤❤ \n             ❤ \n             ❤ \n             ❤ \n             ❤ \n❤       ❤ \n   ❤❤\n\n\n"
        )
        text = text.replace(
            "K",
            "❤               ❤ \n❤          ❤ \n❤     ❤ \n❤❤ \n❤     ❤ \n❤          ❤ \n❤               ❤\n\n\n"
        )
        text = text.replace("L", "❤ \n❤ \n❤ \n❤ \n❤ \n❤ \n❤❤❤❤❤\n\n\n")
        text = text.replace(
            "M",
            "❤                            ❤ \n❤❤               ❤❤ \n❤     ❤     ❤     ❤ \n❤           ❤           ❤ \n❤                            ❤ \n❤                            ❤ \n❤                            ❤\n\n\n"
        )
        text = text.replace(
            "N",
            "❤                           ❤ \n❤❤                    ❤ \n❤     ❤               ❤ \n❤          ❤          ❤ \n❤               ❤     ❤ \n❤                    ❤❤ \n❤                          ❤\n\n\n"
        )
        text = text.replace(
            "O",
            "   ❤❤❤❤      \n❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n     ❤❤❤❤    \n\n \n"
        )
        text = text.replace(
            "P",
            "❤❤❤❤ \n❤                 ❤ \n❤                 ❤ \n❤❤❤❤ \n❤ \n❤ \n❤\n\n\n"
        )
        text = text.replace(
            "Q",
            "    ❤❤❤❤      \n❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n❤          ❤       ❤ \n❤              ❤   ❤ \n     ❤❤❤❤\n                             ❤\n\n\n"
        )
        text = text.replace(
            "R",
            "❤❤❤❤ \n❤               ❤ \n❤               ❤ \n❤❤❤❤ \n❤     ❤ \n❤          ❤ \n❤               ❤\n\n\n"
        )
        text = text.replace(
            "S",
            "     ❤❤❤❤ \n❤ \n❤ \n     ❤❤❤ \n                      ❤ \n                      ❤ \n❤❤❤❤\n\n\n"
        )
        text = text.replace(
            "T",
            "❤❤❤❤❤ \n             ❤ \n             ❤ \n             ❤ \n             ❤ \n             ❤ \n             ❤\n\n\n"
        )
        text = text.replace(
            "U",
            "❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n❤                       ❤ \n     ❤❤❤❤\n\n\n"
        )
        text = text.replace(
            "V",
            "❤                    ❤ \n❤                    ❤ \n❤                    ❤ \n❤                    ❤ \n     ❤          ❤ \n          ❤❤\n             ❤\n\n\n"
        )
        text = text.replace(
            "W",
            "❤                     ❤ \n❤                     ❤ \n❤                     ❤ \n❤                     ❤ \n❤       ❤       ❤ \n❤       ❤       ❤ \n       ❤       ❤\n\n\n"
        )
        text = text.replace(
            "X",
            "❤                         ❤ \n     ❤               ❤ \n          ❤     ❤ \n               ❤ \n          ❤     ❤ \n     ❤               ❤ \n❤                         ❤\n\n\n"
        )
        text = text.replace(
            "Y",
            "❤                         ❤ \n     ❤               ❤ \n          ❤     ❤ \n               ❤ \n               ❤ \n               ❤ \n               ❤\n\n\n"
        )
        text = text.replace(
            "Z",
            "❤❤❤❤❤ \n                      ❤ \n                  ❤ \n             ❤ \n         ❤ \n     ❤ \n❤❤❤❤❤\n\n \n"
        )
        return text.replace("❤", emoji)
    }
}