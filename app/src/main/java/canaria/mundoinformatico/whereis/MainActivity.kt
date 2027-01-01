package canaria.mundoinformatico.whereis

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(
            TextView(this).apply {
                gravity = Gravity.CENTER
                text = getString(R.string.bootstrap_message)
                textSize = 18f
                setPadding(32, 32, 32, 32)
            },
        )
    }
}
