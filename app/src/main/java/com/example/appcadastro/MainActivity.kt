package com.example.appcadastro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appcadastro.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var bd: Databasehandler

    private val launcherListar = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val idSelecionado = result.data?.getIntExtra("id_selecionado", -1) ?: -1
            if (idSelecionado != -1) {
                binding.etId.setText(idSelecionado.toString())
                buscarESelecionarPorId(idSelecionado)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        bd = Databasehandler(this)

        enableEdgeToEdge()
        setContentView(binding.main)

        binding.etDatacadastro.setText(obterDataAtual())

        binding.btSalvar.setOnClickListener {
            if (binding.etNome.text.toString().trim() != "") {
                val age = Agenda(
                    0,
                    binding.etNome.text.toString().trim(),
                    binding.etTelefone.text.toString().trim(),
                    binding.etEmail.text.toString().trim(),
                    binding.etDatacadastro.text.toString().trim()
                )

                bd.incluirAgenda(age)
                limpar()
                Toast.makeText(this, "Salvo com sucesso!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "Preencha o campo Nome",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        binding.btEditar.setOnClickListener {
            val idTexto = binding.etId.text.toString().trim()
            if (idTexto != "" && binding.etNome.text.toString().trim() != "") {
                val age = Agenda(
                    idTexto.toInt(),
                    binding.etNome.text.toString().trim(),
                    binding.etTelefone.text.toString().trim(),
                    binding.etEmail.text.toString().trim(),
                    binding.etDatacadastro.text.toString().trim()
                )

                bd.alterarAgenda(age)
                limpar()
                Toast.makeText(this, "Registro atualizado!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "Selecione um item pelo ID ou lista.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        binding.btExcluir.setOnClickListener {
            if (binding.etId.text.toString().trim() != "") {
                AlertDialog.Builder(this)
                    .setTitle("Confirmação de Exclusão")
                    .setMessage("Deseja realmente excluir este registro?")
                    .setCancelable(false)
                    .setPositiveButton("Sim") { _, _ ->
                        excluir()
                        limpar()
                        Toast.makeText(
                            this,
                            "Item excluído!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton("Não") { dialog, _ ->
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
            val idTexto = binding.etId.text.toString().trim()
            if (idTexto != "") {
                buscarESelecionarPorId(idTexto.toInt())
            } else {
                Toast.makeText(
                    this,
                    "Preencha o campo ID",
                    Toast.LENGTH_LONG
                ).show()
            }
        }


        binding.button14.setOnClickListener {
            ligar()
        }


        binding.button16.setOnClickListener {
            enviarEmail()
        }


        binding.button.setOnClickListener {
            val intent = Intent(this, ListarActivity::class.java)
            launcherListar.launch(intent)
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

    private fun buscarESelecionarPorId(id: Int) {
        val age = bd.pesquisar(id)

        if (age != null) {
            binding.etId.setText(age.id.toString())
            binding.etNome.setText(age.nome)
            binding.etTelefone.setText(age.telefone)
            binding.etEmail.setText(age.email)
            binding.etDatacadastro.setText(age.dataCadastro)
            Toast.makeText(
                this,
                "Selecionado: ${age.nome}",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                this,
                "Registro não encontrado",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun ligar() {
        val telefoneLimpo = binding.etTelefone.text.toString().trim()
        if (telefoneLimpo.isEmpty()) {
            Toast.makeText(
                this,
                "Selecione uma pessoa ou informe um telefone.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$telefoneLimpo")
        }
        startActivity(intent)
    }

    private fun enviarEmail() {
        val emailDestino = binding.etEmail.text.toString().trim()
        if (emailDestino.isEmpty()) {
            Toast.makeText(
                this,
                "Selecione uma pessoa ou informe um e-mail.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val nomePessoa = binding.etNome.text.toString().trim()
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(emailDestino))
            if (nomePessoa.isNotEmpty()) {
                putExtra(Intent.EXTRA_SUBJECT, "Contato - $nomePessoa")
            }
        }

        try {
            startActivity(Intent.createChooser(intent, "Enviar e-mail com:"))
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Nenhum aplicativo de e-mail encontrado.",
                Toast.LENGTH_SHORT
            ).show()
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
            binding.etId.text.toString().trim().toInt(),
            "",
            "",
            "",
            ""
        )

        bd.excluirAgenda(age)
    }

    private fun obterDataAtual(): String {
        val formatador = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return formatador.format(Date())
    }
}