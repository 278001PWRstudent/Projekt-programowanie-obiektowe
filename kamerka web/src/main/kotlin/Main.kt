import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.SwingUtilities

fun main() {
    SwingUtilities.invokeLater {
        val frame = JFrame("Podgląd z kamerki")
        frame.setSize(1600, 1200)
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.add(JLabel("Tu wkrótce będzie obraz z kamerki "))
        frame.isVisible = true
    }
}