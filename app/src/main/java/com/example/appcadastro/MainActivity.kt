package com.example.appcadastro

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appcadastro.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var bd: Databasehandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        bd = Databasehandler(this)

        enableEdgeToEdge()
        // setContentView(R.layout.activity_main)
        setContentView(binding.main)

        binding.etDatacadastro.setText(obterDataAtual())

        binding.btSalvar.setOnClickListener {
            if (binding.etNome.text.toString() != "") {
                val age = Agenda(
                    0,
                    binding.etNome.text.toString(),
                    binding.etTelefone.text.toString(),
                    binding.etEmail.text.toString(),
                    binding.etDatacadastro.text.toString()
                )

                bd.incluirAgenda(age)
                limpar()
            } else {
                Toast.makeText(
                    this,
                    "Preencha o campo Nome",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        binding.btEditar.setOnClickListener {
            if (binding.etNome.text.toString() != "") {
                val age = Agenda(
                    binding.etId.text.toString().toInt(),
                    binding.etNome.text.toString(),
                    binding.etTelefone.text.toString(),
                    binding.etEmail.text.toString(),
                    binding.etDatacadastro.text.toString()
                )

                bd.alterarAgenda(age)
                limpar()
            } else {
                Toast.makeText(
                    this,
                    "Selecione um item.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        binding.btExcluir.setOnClickListener {
            if (binding.etId.text.toString() != "") {
                AlertDialog.Builder(this)
                    .setTitle("Confirmação de Exclusão")
                    .setMessage("Deseja realmente excluir este registro?")
                    .setCancelable(false) // Impede fechar ao tocar fora da caixa
                    .setPositiveButton("Sim") { dialog, which ->
                        // Bloco que será executado quando o usuário clicar no botão "Sim"
                        excluir()
                        limpar()
                        Toast.makeText(
                            this,
                            "Item excluído!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton("Não") { dialog, which ->
                        // Ação opcional ao clicar em "Não" (ou pode passar null para apenas fechar)
                        dialog.dismiss()
                    }
                    .show()
            } else {
                Toast.makeText(
                    this,
                    "Selecione um cliente.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        binding.btConsultarPorId.setOnClickListener {
            if (binding.etId.text.toString() != "") {
                val age: Agenda?
                age = bd.pesquisar(binding.etId.text.toString().toInt())

                if (age != null) {
                    binding.etNome.setText(age.nome)
                    binding.etTelefone.setText(age.telefone)
                    binding.etEmail.setText(age.email)
                    binding.etDatacadastro.setText(age.dataCadastro)
                } else {
                    Toast.makeText(
                        this,
                        "Registro não encontrado",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } else {
                Toast.makeText(
                    this,
                    "Preencha o campo ID",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        binding.btLimpar.setOnClickListener {
            limpar()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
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

    private fun limpar() {
        binding.etId.setText("")
        binding.etNome.setText("")
        binding.etTelefone.setText("")
        binding.etEmail.setText("")
        binding.etDatacadastro.setText(obterDataAtual())
        binding.etNome.requestFocus()
    }

    private fun excluir() {
        val age = Agenda(
            binding.etId.text.toString().toInt(),
            "",
            "",
            "",
            ""
        )

        bd.excluirAgenda(age)
    }

    private fun obterDataAtual(): String {
        val data: String
        val formatador = SimpleDateFormat("dd/MM/yyyy")

        data = formatador.format(Date())

        return data
    }
}