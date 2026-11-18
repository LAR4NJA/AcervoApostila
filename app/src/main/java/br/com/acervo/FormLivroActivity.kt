package br.com.acervo

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.com.acervo.data.LivroDao
import br.com.acervo.data.LivroDaoSQLite
import br.com.acervo.model.Livro
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class FormLivroActivity : AppCompatActivity() {

    private lateinit var dao: LivroDao
    private lateinit var tilTitulo: TextInputLayout
    private lateinit var tilAutor: TextInputLayout
    private lateinit var tilAno: TextInputLayout
    private lateinit var edtTitulo: TextInputEditText
    private lateinit var edtAutor: TextInputEditText
    private lateinit var edtAno: TextInputEditText
    private lateinit var edtGenero: TextInputEditText
    private lateinit var swtLido: MaterialSwitch

    private var idLivro = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_form_livro)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val espaco = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(espaco.left, espaco.top, espaco.right, espaco.bottom)
            insets
        }

        dao = LivroDaoSQLite(this)
        tilTitulo = findViewById(R.id.tilTitulo)
        tilAutor = findViewById(R.id.tilAutor)
        tilAno = findViewById(R.id.tilAno)
        edtTitulo = findViewById(R.id.edtTitulo)
        edtAutor = findViewById(R.id.edtAutor)
        edtAno = findViewById(R.id.edtAno)
        edtGenero = findViewById(R.id.edtGenero)
        swtLido = findViewById(R.id.swtLido)

        idLivro = intent.getLongExtra(EXTRA_ID, 0L)
        if (idLivro != 0L) {
            findViewById<TextView>(R.id.txtTituloTela).setText(R.string.titulo_editar)
            if (savedInstanceState == null) {
                preencherCampos()
            }
        }

        findViewById<Button>(R.id.btnSalvar).setOnClickListener { salvar() }
        findViewById<Button>(R.id.btnCancelar).setOnClickListener { finish() }
    }

    override fun onDestroy() {
        dao.close()
        super.onDestroy()
    }

    private fun preencherCampos() {
        val livro = dao.buscarPorId(idLivro)
        if (livro == null) {
            Toast.makeText(this, R.string.livro_nao_encontrado, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        edtTitulo.setText(livro.titulo)
        edtAutor.setText(livro.autor)
        edtAno.setText(livro.ano.toString())
        edtGenero.setText(livro.genero)
        swtLido.isChecked = livro.lido
    }

    private fun salvar() {
        val titulo = edtTitulo.text.toString().trim()
        val autor = edtAutor.text.toString().trim()
        val ano = edtAno.text.toString().trim().toIntOrNull()
        val genero = edtGenero.text.toString().trim()

        val erroObrigatorio = getString(R.string.erro_obrigatorio)
        tilTitulo.error = if (titulo.isEmpty()) erroObrigatorio else null
        tilAutor.error = if (autor.isEmpty()) erroObrigatorio else null
        tilAno.error = if (ano == null || ano !in 1..2100) {
            getString(R.string.erro_ano)
        } else {
            null
        }

        if (titulo.isEmpty() || autor.isEmpty() || ano == null || ano !in 1..2100) {
            return
        }

        val livro = Livro(
            id = idLivro,
            titulo = titulo,
            autor = autor,
            ano = ano,
            genero = genero.ifEmpty { getString(R.string.sem_genero) },
            lido = swtLido.isChecked
        )

        val salvou = if (idLivro == 0L) {
            dao.inserir(livro) != -1L
        } else {
            dao.atualizar(livro) > 0
        }

        if (!salvou) {
            Toast.makeText(this, R.string.erro_salvar_livro, Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, R.string.livro_salvo, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}