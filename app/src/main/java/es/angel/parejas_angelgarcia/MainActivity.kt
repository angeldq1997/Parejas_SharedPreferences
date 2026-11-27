package es.angel.parejas_angelgarcia

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import es.angel.parejas_angelgarcia.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding : ActivityMainBinding
    private lateinit var prefs : SharedPreferences
    private var boardGameId : Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initComponents()
        initListeners()
    }

    override fun onResume() {
        loadBoardGames()
        super.onResume()
    }

    private fun loadBoardGames() {
        val totalGames = prefs.getInt("board_games_total", 0)
        val textTotal = "Board games: $totalGames"
        binding.mainTvTotal.text = textTotal
        if (totalGames == 0){
            binding.mainLvBoardgames.adapter = ArrayAdapter(this, android.R.layout.simple_selectable_list_item, arrayOf(getText(R.string.main_prefs_no_games)))
            Toast.makeText(this, R.string.main_prefs_no_games,Toast.LENGTH_LONG).show()
        } else {
            val boardGameList = mutableListOf<BoardGame>()
            for (i in 1..totalGames){
                val boardGame = setBoardGame(i)
                boardGameList.add(boardGame)
            }
            val text = boardGameList.map { "${it.id})  ${it.name}: D: ${it.designer}, A: ${it.artist}, P: ${it.publisher}, players: ${it.players}, P.Time: ${it.playingTime}, R.Age: ${it.age}, Diff.: ${it.difficulty}" }
            binding.mainLvBoardgames.adapter =  ArrayAdapter(this, android.R.layout.simple_selectable_list_item, text)
        }
    }

    private fun initComponents() {
        prefs = getSharedPreferences("boardgames", Context.MODE_PRIVATE)
        binding.mainLvBoardgames.adapter = ArrayAdapter(this, android.R.layout.simple_selectable_list_item, arrayOf(getText(R.string.main_prefs_no_games)))
        val total = "Board games: " + prefs.getInt("board_games_total", 0)
        binding.mainTvTotal.text = total
    }

    private fun initListeners() {
        binding.mainLvBoardgames.setOnItemClickListener { parent, _, position, _ ->
            val element : String = parent.getItemAtPosition(position) as String
            boardGameId = element.substringBefore(')').toInt()
        }

        binding.mainBtEdit.setOnClickListener {
            if ( boardGameId != -1 ) {
                val i = Intent(this, FormActivity::class.java)
                i.putExtra("parameter_id", boardGameId)
                startActivity(i)
            } else {
                Toast.makeText(this, R.string.main_error_not_selected, Toast.LENGTH_LONG).show()
            }
        }

        binding.mainBtAdd.setOnClickListener {
            val i = Intent(this, FormActivity::class.java)
            startActivity(i)
        }

        binding.mainBtRemove.setOnClickListener {
            if (boardGameId != -1){
                val i = boardGameId
                val total = prefs.getInt("board_games_total", 0)
                prefs.edit {
                    remove("id_$i")
                    remove("name_$i")
                    remove("artist_$i")
                    remove("publisher_$i")
                    remove("players_$i")
                    remove("playing_time_$i")
                    remove("age_$i")
                    remove("difficulty_$i")
                    putInt("board_games_total", total-1 )
                        .commit()
                }
                Toast.makeText(this, R.string.main_delete_successful,Toast.LENGTH_LONG).show()
            }
            loadBoardGames()
        }

        binding.mainBtSearch.setOnClickListener {
            if (binding.mainEtSearch.text.isNotEmpty()) {
                if (binding.mainRbId.isChecked) {
                    searchById()
                } else if (binding.mainRbName.isChecked) {
                    searchByName()
                } else {
                    Toast.makeText(this, R.string.main_error_radio_not_selected, Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, R.string.main_error_empty_search, Toast.LENGTH_LONG).show()
            }
        }
    }

    fun searchByName() {
        if (!binding.mainEtSearch.text.toString().isValidInt()) {
            val totalGames = prefs.getInt("board_games_total", 0)

            for (i in 1..totalGames){
                val name = prefs.getString("name_${i}", "Unknown game")
                if (binding.mainEtSearch.text.toString().equals( name , ignoreCase = true)){
                    Toast.makeText(this, R.string.main_game_found, Toast.LENGTH_LONG).show()
                    val boardGame = setBoardGame(i)
                    val text = arrayOf(boardGame).map { "${it.id})  ${it.name}: D: ${it.designer}, A: ${it.artist}, P: ${it.publisher}, players: ${it.players}, P.Time: ${it.playingTime}, R.Age: ${it.age}, Diff.: ${it.difficulty}" }
                    binding.mainLvBoardgames.adapter = ArrayAdapter(this, android.R.layout.simple_selectable_list_item, text)
                }
            }
        }
    }

    private fun searchById() {
        if (binding.mainEtSearch.text.toString().isValidInt()) {
            val i = binding.mainEtSearch.text.toString().toInt()
            val boardGame = setBoardGame(i);

            if (boardGame.name != "Unknown game") {
                Toast.makeText(this, R.string.main_game_found, Toast.LENGTH_LONG).show()
                val text = arrayOf(boardGame).map { "${it.id})  ${it.name}: D: ${it.designer}, A: ${it.artist}, P: ${it.publisher}, players: ${it.players}, P.Time: ${it.playingTime}, R.Age: ${it.age}, Diff.: ${it.difficulty}" }
                binding.mainLvBoardgames.adapter = ArrayAdapter(this, android.R.layout.simple_selectable_list_item, text)
            } else {
                Toast.makeText(this, R.string.main_game_not_found, Toast.LENGTH_LONG).show()
                binding.mainLvBoardgames.adapter = ArrayAdapter(this, android.R.layout.simple_selectable_list_item, arrayOf(getText(R.string.main_prefs_no_games)))
            }
        }
    }

    private fun setBoardGame (i : Int) : BoardGame{
        val id = prefs.getInt("id_${i}", i)
        val name = prefs.getString("name_${i}", "Unknown game")
        val designer = prefs.getString("designer_${i}", "Unknown designer")
        val artist = prefs.getString("artist_${i}", "Unknown artist")
        val publisher = prefs.getString("publisher_${i}", "Unknown publisher")
        val players = prefs.getString("players_${i}", "Unknown players")
        val playingTime = prefs.getString("playing_time_${i}", "Unknown playing time")
        val age = prefs.getString("age_${i}", "Unknown age")
        val difficulty = prefs.getString("difficulty_${i}", "Unknown difficulty")
        return BoardGame(id, name!!, designer!!, artist!!, publisher!!, players!!, playingTime!!, age!!, difficulty!!)
    }

    fun String.isValidInt() = toIntOrNull() != null
}