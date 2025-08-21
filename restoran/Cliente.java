public class Cliente {
  private String nombre;
  private Plato platoElegido;

  public Cliente(String nombre) {
    this.nombre = nombre;
  }

  public void elegirPlato(Plato plato) {
    this.platoElegido = plato;
    String mensaje = String.format("El cliente %s eligió el plato %s", nombre, platoElegido.getNombre());
    System.out.println(mensaje);
  }
}
