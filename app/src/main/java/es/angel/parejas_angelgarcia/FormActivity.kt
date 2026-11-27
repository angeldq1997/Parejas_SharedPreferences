package es.angel.parejas_angelgarcia

import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.edit
import es.angel.parejas_angelgarcia.databinding.ActivityFormBinding

class FormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFormBinding
    private lateinit var prefs: SharedPreferences

    private var boardGameId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        retrieveBGId(savedInstanceState)
        initComponents()
        initListeners()
    }

    private fun retrieveBGId(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            val extras: Bundle? = intent.extras
            boardGameId = extras?.getInt("parameter_id") ?: -1
        }
    }

    private fun initComponents() {
        prefs = getSharedPreferences("boardgames", MODE_PRIVATE)
        if (boardGameId != -1) {
            //Edit game
            val i = boardGameId
            binding.formEtTitle.setText(prefs.getString("name_${i}", "Unknown game"))
            binding.formEtDesigner.setText(prefs.getString("designer_${i}", "Unknown designer"))
            binding.formEtArtist.setText(prefs.getString("artist_${i}", "Unknown artist"))
            binding.formEtPublisher.setText(prefs.getString("publisher_${i}", "Unknown publisher"))
            binding.formEtPlayers.setText(prefs.getString("players_${i}", "Unknown players"))
            binding.formEtPlayingTime.setText(prefs.getString("playing_time_${i}", "Unknown playing time"))
            binding.formEtAge.setText(prefs.getString("age_${i}", "Unknown age"))
            binding.formEtDifficulty.setText(prefs.getString("difficulty_${i}", "Unknown difficulty"))
        }
    }

    private fun initListeners() {
        binding.formBtChange.setOnClickListener {
            if (allFilled()) {
                if (boardGameId == -1) {
                    //Add game
                    val totalGames = prefs.getInt("board_games_total", 0)
                    editPreferences(totalGames + 1)
                    Toast.makeText(this, R.string.form_added_succesful, Toast.LENGTH_LONG).show()
                    finish()

                } else {
                    //Edit game
                    editPreferences(boardGameId)
                    Toast.makeText(this, R.string.form_added_succesful, Toast.LENGTH_LONG).show()
                    finish()
                }

            } else {
                Toast.makeText(this, R.string.main_error_empty_field, Toast.LENGTH_LONG).show()
            }
        }

        binding.formBtCancel.setOnClickListener {
            finish()
        }
    }

    private fun editPreferences(i: Int) {
        prefs.edit {
            putInt("id_$i", i)
            putString("name_$i", binding.formEtTitle.text.toString())
            putString("designer_$i", binding.formEtDesigner.text.toString())
            putString("artist_$i", binding.formEtArtist.text.toString())
            putString("publisher_$i", binding.formEtPublisher.text.toString())
            putString("players_$i", binding.formEtPlayers.text.toString())
            putString("playing_time_$i", binding.formEtPlayingTime.text.toString())
            putString("age_$i", binding.formEtAge.text.toString())
            putString("difficulty_$i", binding.formEtDifficulty.text.toString())
            putInt("board_games_total", i)
                .commit()
        }
    }

    private fun allFilled(): Boolean {
        return binding.formEtTitle.text.isNotEmpty() &&
                binding.formEtDesigner.text.isNotEmpty() &&
                binding.formEtArtist.text.isNotEmpty() &&
                binding.formEtPublisher.text.isNotEmpty() &&
                binding.formEtPlayers.text.isNotEmpty() &&
                binding.formEtPlayingTime.text.isNotEmpty() &&
                binding.formEtAge.text.isNotEmpty() &&
                binding.formEtDifficulty.text.isNotEmpty()
    }
}