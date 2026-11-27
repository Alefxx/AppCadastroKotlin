package com.example.appcadastro

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class Databasehandler(context: Context) : SQLiteOpenHelper(
    context,
    "bdAgenda",
    null,
    1
) {

    override fun onCreate(bd: SQLiteDatabase?) {
        bd?.execSQL(
            "CREATE TABLE agenda(" +
                    "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nome TEXT, " +
                    "telefone TEXT, " +
                    "email TEXT, " +
                    "datacadastro TEXT)"
        )
    }

    override fun onUpgrade(
        bd: SQLiteDatabase?,
        oldVersion: Int,
        newVersion: Int
    ) {
        bd?.execSQL("DROP TABLE IF EXISTS agenda")
        onCreate(bd)
    }

    fun incluirAgenda(age: Agenda) {
        val bd = this.writableDatabase

        val valores = ContentValues()
        valores.put("nome", age.nome)
        valores.put("telefone", age.telefone)
        valores.put("email", age.email)
        valores.put("datacadastro", age.dataCadastro)

        bd.insert("agenda", null, valores)
        bd.close()
    }

    fun alterarAgenda(age: Agenda) {
        val bd = writableDatabase
        val valores = ContentValues()

        valores.put("nome", age.nome)
        valores.put("telefone", age.telefone)
        valores.put("email", age.email)
        valores.put("datacadastro", age.dataCadastro)

        bd.update(
            "agenda",
            valores,
            "_id = ?",
            arrayOf(age.id.toString())
        )

        bd.close()
    }

    fun excluirAgenda(age: Agenda) {
        val bd = writableDatabase

        bd.delete(
            "agenda",
            "_id = ?",
            arrayOf(age.id.toString())
        )

        bd.close()
    }

    fun pesquisar(id: Int): Agenda? {
        val bd = this.readableDatabase

        val cursor = bd.query(
            "agenda",
            null,
            "_id = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        var age: Agenda? = null
        if (cursor.moveToFirst()) {
            age = Agenda(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getString(4)
            )
        }

        cursor.close()
        bd.close()
        return age
    }

    fun listar(): MutableList<Agenda> {
        val bd = this.readableDatabase

        val cursor = bd.query(
            "agenda",
            null,
            null,
            null,
            null,
            null,
            "_id ASC"
        )

        val listaAgenda = mutableListOf<Agenda>()

        while (cursor.moveToNext()) {
            val age = Agenda(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getString(4)
            )
            listaAgenda.add(age)
        }

        cursor.close()
        bd.close()
        return listaAgenda
    }
}