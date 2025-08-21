public class Hello {
  public static void main(String[] args) {

    Saludador saludador1 = new Saludador("hola fran");
    saludador1.saludar();

    Saludador saludador2 = new Saludador("hola martin");
    saludador2.gritar();

    saludador2.saludar();

    saludador1.gritar();
  }
}
