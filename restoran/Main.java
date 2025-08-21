public class Main {
  public static void main(String[] args) {
    System.out.println("*******  Iniciando main *********");
    Cliente cliente1 = new Cliente("Fran");

    Plato plato1 = new Plato();
    plato1.setNombre("Almóndigas");
    plato1.setPrecio(5.0);

    cliente1.elegirPlato(plato1);
  }
}
