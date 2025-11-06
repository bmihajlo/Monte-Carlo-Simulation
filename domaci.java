package org.example;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class domaci extends Frame {
    private ArrayList<Integer> lista = new ArrayList<Integer>();
    public double frenkv = 0;
    private int brojac, n=1;

    private class izlaz extends Dialog {
        public izlaz(Frame owner) {
            super(owner);
            setBounds(400, 300, 500, 500);
            setTitle("Objasnjenje");
            owner.setVisible(false);
            Button kraj = new Button("Zatvori");
            kraj.addActionListener((ae) -> {
                izlaz.this.dispose();
                domaci.this.dispose();

            });

            Panel botPan = new Panel();
            botPan.add(kraj);

            Label l1 = new Label(" Na osnovu geometrijske verovatnoce, znamo da je verovatnoca za ovaj slucaj jednaka 1/2.");
            Label l2 = new Label(" Na osnovu Monte-Karlo metode, za ovaj zadatak smo dobili priblizno : ");
            Label lb = new Label(String.format(" %.4g sa %d iteracija generisanja dve slucajna broja.", frenkv, brojac));

            Panel cet = new Panel();
            cet.setLayout(new GridLayout(0, 1));
            cet.add(l1);
            cet.add(l2);
            cet.add(lb);

            add(botPan, BorderLayout.SOUTH);
            add(cet, BorderLayout.CENTER);

            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    izlaz.this.dispose();
                    domaci.this.dispose();
                }

            });

            pack();
            setVisible(true);

        }

    }

    private class mycanvas extends Canvas implements Runnable {
        public Thread nit = new Thread(this);
        public mycanvas() {
            setBackground(Color.WHITE);

        }

        @Override
        public void paint(Graphics g) {
            g.setColor(Color.LIGHT_GRAY);
            super.paint(g);
        }

        @Override
        public void run() {
            Graphics g = this.getGraphics();
            g.setColor(Color.BLACK);
            int i;
            double a,b;
            g.drawLine(25, 0, 25, this.getHeight());
            g.drawLine(0, this.getHeight() - 25, this.getWidth(), this.getHeight() - 25);

            g.setColor(Color.CYAN);
            g.drawLine(25, 25, this.getWidth() - 25, this.getHeight() - 25);

            g.setColor(Color.BLACK);
            g.drawString("y", 15, 7);
            g.drawString("1", 15, 25);
            g.drawString("1", this.getWidth() - 30, this.getHeight() - 10);
            g.drawString("x", this.getWidth() - 10, this.getHeight() - 11);

            i = 0;
            g.setColor(Color.RED);
            while (!nit.isInterrupted()) {
                a = Math.random();
                b = Math.random();
                if (a + b > 1)
                    lista.add(1);
                else
                    lista.add(0);

                System.out.println("a: " + a + " b: " + b);
                g.fillOval((int) (29 + a * (this.getWidth() - 62)), (int) (this.getHeight() - 31 - b * (this.getWidth() - 62)), 6, 6);
                i++;
                g.setColor(Color.CYAN);
                g.drawLine(25, 25, this.getWidth() - 25, this.getHeight() - 25);
                g.setColor(Color.RED);
                if (i == n)
                    nit.interrupt();
            }
            brojac = i;
            frenkv = 0;
            for (Integer k : lista) {
                frenkv += k;
            }
            frenkv /= lista.size();

            Font ft = new Font("Arial", Font.BOLD, 20);
            g.setFont(ft);
            g.setColor(Color.BLUE);
            g.drawString(String.format("Relativna frenkvencija jedinica: %.4g", frenkv), 35, 20);
            System.out.println(frenkv);
        }

    }

    private mycanvas canv = new mycanvas();

    private class diaalog extends Dialog {
        private TextField tf = new TextField();
        public void paint(Graphics g) {
            super.paint(g);
        }

        public diaalog(Frame owner) {
            super(owner);
            Button ok = new Button("Ok");
            ok.setEnabled(false);

            setBounds(owner.getX() + owner.getWidth() / 2 - 100, owner.getY() + owner.getHeight() / 2 - 150, 200, 300);
            setResizable(false);
            setModalityType(ModalityType.APPLICATION_MODAL);
            Panel gornji = new Panel();
            Panel unos = new Panel();
            tf.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    ok.setEnabled(true);
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        try {
                            if (!(tf.getText().toString().equals(""))){
                                n = Integer.parseInt(tf.getText().toString());
                                if (n > 0) {
                                    canv.nit.start();
                                    diaalog.this.dispose();
                                }
                            }
                        } catch (Exception ep) {
                        }
                    }
                }
            });

            Panel bot = new Panel();
            ok.addActionListener((ae) -> {
                try {
                    if (!(tf.getText().toString().equals(""))){
                        n = Integer.parseInt(tf.getText().toString());
                        if (n > 0) {
                            canv.nit.start();
                            diaalog.this.dispose();
                        }
                    }
                } catch (Exception ep) {
                }

            });
            bot.add(ok);
            unos.add(new Label("Unos N"));
            unos.add(tf);
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    domaci.this.dispose();
                    diaalog.this.dispose();
                }
            });
            gornji.setLayout(new GridLayout(0, 1));
            gornji.add(unos);
            add(bot, BorderLayout.SOUTH);
            add(gornji, BorderLayout.CENTER);
            pack();
            setVisible(true);
        }
    }

    public domaci() {
        setBounds(500, 200, 500, 500);
        setTitle("Simalacija Monte Karlo metoda");
        setResizable(false);
        setBackground(Color.LIGHT_GRAY);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                canv.nit.interrupt();
                new Dialog(new izlaz(domaci.this));
            }

            @Override
            public void windowOpened(WindowEvent e) {
                new Dialog(new diaalog(domaci.this));
            }
        });
        add(canv, BorderLayout.CENTER);
        setVisible(true);
    }

    public static void main(String[] args) {
        new domaci();

    }
}
