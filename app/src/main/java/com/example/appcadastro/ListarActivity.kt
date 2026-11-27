package com.example.appcadastro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appcadastro.databinding.ActivityListarBinding

class ListarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarBinding
    private lateinit var bd: Databasehandler
    private var listaContatos: MutableList<Agenda> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListarBinding.inflate(layoutInflater)
        bd = Databasehandler(this)

        enableEdgeToEdge()
        setContentView(binding.mainListar)

        carregarLista()

        binding.lvAgenda.setOnItemClickListener { _, _, position, _ ->
            val selecionado = listaContatos[position]
            val intentRetorno = Intent().apply {
                putExtra("id_selecionado", selecionado.id)
            }
            setResult(Activity.RESULT_OK, intentRetorno)
            finish()
        }

        binding.btVoltar.setOnClickListener {
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainListar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
    }

    private fun carregarLista() {
        listaContatos = bd.listar()

        if (listaContatos.isEmpty()) {
            Toast.makeText(
                this,
                "Nenhum registro salvo.",
                Toast.LENGTH_SHORT
            ).show()
        }

        val itensExibicao = listaContatos.map { age ->
            "ID: ${age.id} | ${age.nome}\nTel: ${age.telefone} | E-mail: ${age.email}"
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            itensExibicao
        )
        binding.lvAgenda.adapter = adapter
    }
}