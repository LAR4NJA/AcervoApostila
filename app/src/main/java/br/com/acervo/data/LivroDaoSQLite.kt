package br.com.acervo.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import br.com.acervo.model.Livro

class LivroDaoSQLite(context: Context) : LivroDao {

    private val banco = BancoHelper(context.applicationContext)

    override fun listarTodos(): List<Livro> {
        val livros = mutableListOf<Livro>()

        banco.readableDatabase.query(
            BancoHelper.TABELA_LIVROS,
            null,
            null,
            null,
            null,
            null,
            "${BancoHelper.COL_TITULO} COLLATE NOCASE ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                livros.add(cursorParaLivro(cursor))
            }
        }

        return livros
    }

    override fun buscarPorId(id: Long): Livro? {
        return banco.readableDatabase.query(
            BancoHelper.TABELA_LIVROS,
            null,
            "${BancoHelper.COL_ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        ).use { cursor ->
            if (cursor.moveToFirst()) cursorParaLivro(cursor) else null
        }
    }

    override fun inserir(livro: Livro): Long {
        return banco.writableDatabase.insert(
            BancoHelper.TABELA_LIVROS,
            null,
            paraContentValues(livro)
        )
    }

    override fun atualizar(livro: Livro): Int {
        return banco.writableDatabase.update(
            BancoHelper.TABELA_LIVROS,
            paraContentValues(livro),
            "${BancoHelper.COL_ID} = ?",
            arrayOf(livro.id.toString())
        )
    }

    override fun excluir(id: Long): Int {
        return banco.writableDatabase.delete(
            BancoHelper.TABELA_LIVROS,
            "${BancoHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    override fun close() {
        banco.close()
    }

    private fun paraContentValues(livro: Livro) = ContentValues().apply {
        put(BancoHelper.COL_TITULO, livro.titulo)
        put(BancoHelper.COL_AUTOR, livro.autor)
        put(BancoHelper.COL_ANO, livro.ano)
        put(BancoHelper.COL_GENERO, livro.genero)
        put(BancoHelper.COL_LIDO, if (livro.lido) 1 else 0)
    }

    private fun cursorParaLivro(cursor: Cursor) = Livro(
        id = cursor.getLong(cursor.getColumnIndexOrThrow(BancoHelper.COL_ID)),
        titulo = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_TITULO)),
        autor = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_AUTOR)),
        ano = cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.COL_ANO)),
        genero = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_GENERO)),
        lido = cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.COL_LIDO)) == 1
    )
}