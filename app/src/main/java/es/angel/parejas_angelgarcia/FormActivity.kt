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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initComponents()
        initListeners()
    }

    private fun initComponents() {
        prefs = getSharedPreferences("boardgames", MODE_PRIVATE)
    }

    private fun initListeners() {
        binding.formBtChange.setOnClickListener {
            if (allFilled()) {
                val totalGames = prefs.getInt("board_games_total", 0)
                if ( totalGames == 0) {
                    editPreferences((0 + 1))
                    Toast.makeText(this, R.string.form_added_succesful, Toast.LENGTH_LONG).show()
                    finish()

                } else {
                    editPreferences(totalGames+1)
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
            putInt("board_games_total", i )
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