package graflab.ui.tabs;

import graflab.ui.*;

import javax.swing.*;
import java.awt.*;

/**
 * Qisqa nazariya: har bir algoritm nima qiladi, formulasi va murakkabligi.
 */
public class TheoryTab extends AlgoTab {

    public TheoryTab(AppContext app) {
        super(app, "Nazariya", Theme.MUTED);
        setLayout(new BorderLayout());
        JPanel grid = Theme.transparent(new GridLayout(2, 3, 12, 12));
        grid.add(card("1", "Bog'lanish darajasi", "O(V + E)", Theme.RED,
                "Tugun darajasi <b>deg(v)</b> — unga tegib turgan qirralar soni. "
                        + "Juftlik bog'lanish darajasi <b>λ(u,v)</b> — u va v ni ajratish uchun kesilishi kerak bo'lgan eng kam qirralar soni, "
                        + "<b>κ(u,v)</b> — eng kam tugunlar soni (Menger teoremasi, maksimal oqim)."));
        grid.add(card("2", "Floyd–Warshall", "O(V³)", Theme.YELLOW,
                "Barcha juftliklar orasidagi eng qisqa masofalar. Har bir k tugun uchun:<br>"
                        + "<b>d[i][j] = min(d[i][j], d[i][k] + d[k][j])</b>.<br>"
                        + "Dinamik dasturlash: k-qadamdan keyin faqat 1..k tugunlar orqali o'tgan yo'llar hisobga olingan."));
        grid.add(card("3", "Degree va Closeness", "O(V²)", Theme.GREEN,
                "<b>C<sub>D</sub>(v) = deg(v)/(n−1)</b> — bevosita aloqalar ulushi.<br>"
                        + "<b>C<sub>C</sub>(v) = (n−1)/Σ d(v,u)</b> — barchaga o'rtacha qanchalik yaqin. "
                        + "Bog'lanmagan grafda Wasserman–Faust tuzatmasi qo'llaniladi."));
        grid.add(card("4", "Betweenness (Brandes)", "O(V·E + V² log V)", Theme.PINK,
                "<b>C<sub>B</sub>(v) = Σ σ<sub>st</sub>(v)/σ<sub>st</sub></b> — v orqali o'tuvchi eng qisqa yo'llar ulushi. "
                        + "Yuqori qiymat — «ko'prik», vositachi tugun. Natija (n−1)(n−2) ga normallashtirilgan."));
        grid.add(card("5", "PageRank", "O(k·E)", Theme.RED,
                "<b>PR(v) = (1−d)/n + d·Σ PR(u)/out(u)</b>. Muhim tugunlardan havola olgan tugun muhimroq. "
                        + "d = 0.85, chiqish yo'q tugunlar ehtimoli hammaga teng taqsimlanadi; |Δ| &lt; 10<sup>−6</sup> bo'lguncha takrorlanadi."));
        grid.add(card("6", "Barqarorlik (Tarjan)", "O(V + E)", Theme.YELLOW,
                "<b>Kesish tuguni</b> va <b>ko'prik</b> — olib tashlansa graf bo'linib ketadi (Tarjan DFS, low-link). "
                        + "Barqarorlik indeksi — global samaradorlik <b>E = Σ 1/d(u,v) / n(n−1)</b>: tugun yo'qolganda qancha tushishi o'lchanadi."));
        add(ScrollBox.of(grid), BorderLayout.CENTER);
    }

    private static JComponent card(String num, String title, String cx, Color c, String html) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(0, 8));
        p.accent(c, true);
        p.setBorder(Theme.pad(12, 14, 12, 14));
        JPanel head = Theme.transparent(new BorderLayout(8, 0));
        head.add(new SectionCard.Badge(num, c), BorderLayout.WEST);
        head.add(Theme.wrap("<b>" + title + "</b>", 14.5f, Theme.TEXT), BorderLayout.CENTER);
        head.add(new Pill(cx, c), BorderLayout.EAST);
        p.add(head, BorderLayout.NORTH);
        JLabel body = Theme.wrap(html, 12.5f, Theme.TEXT);
        body.setVerticalAlignment(SwingConstants.TOP);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
    }
}
