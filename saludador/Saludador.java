public class Saludador {
  private String saludo;

  public Saludador(String saludo) {
    this.saludo = saludo;
  }

  public void saludar() {
    System.out.println("Este es el saludo: " + this.saludo);
  }

  public void gritar() {
    this.saludo = this.saludo.toUpperCase();

    System.out.println(this.saludo + "!!!!");

    // this.saludar();
  }
}
