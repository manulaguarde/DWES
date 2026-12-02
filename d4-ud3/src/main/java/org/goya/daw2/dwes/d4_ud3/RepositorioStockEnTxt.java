package org.goya.daw2.dwes.d4_ud3;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

public class RepositorioStockEnTxt {
    
    protected Map<String, Producto> stock;
    protected final static String RUTA_FICHERO = "stock.txt";

    public RepositorioStockEnTxt() {
        super();
        stock = load();
    }

    public Map<String, Producto> load() {
    	// Usamos LinkedHashMap en vez de HashMap para que los productos salgan siempre en el mismo orden
        Map<String, Producto> res = new LinkedHashMap<>();
        try (BufferedReader entrada = new BufferedReader(new FileReader(RUTA_FICHERO))) {
            String linea;
            while ((linea = entrada.readLine()) != null) {
                String[] campos = linea.split(":");
                // Ahora esperamos 3 campos: nombre:stock:precio
                if (campos.length == 3) {
                    String nombre = campos[0];
                    int cantidad = Integer.parseInt(campos[1]);
                    double precio = Double.parseDouble(campos[2]);
                    res.put(nombre, new Producto(nombre, cantidad, precio));
                } else {
                    System.err.println("Error: línea no válida -> " + linea);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Aviso: todavía no existe el archivo " + RUTA_FICHERO);
        } catch (IOException e) {
            System.err.println("Problema leyendo archivo " + RUTA_FICHERO);
        }
        return res;
    }

    public boolean save() {
        try (PrintWriter salida = new PrintWriter(new FileWriter(RUTA_FICHERO))) {
            for (Producto p : stock.values()) {
                // Guardamos en formato Producto:Stock:Precio
            	salida.println(p.getNombre() + ":" + p.getStock() + ":" + p.getPrecio());
            }
        } catch (IOException e1) {
            System.err.println("ERROR GUARDANDO STOCK");
            return false;
        }
        return true;
    }

    public Map<String, Producto> getAll() {
        return stock;
    }

    public Producto getOne(String nombreProducto) {
        return stock.get(nombreProducto);
    }

    public void add(String nombre, int cantidad, double precio) {
        stock.put(nombre, new Producto(nombre, cantidad, precio));
        save();
    }

    public void modifyStock(String nombre, int nuevaCantidad) {
        Producto p = stock.get(nombre);
        if (p != null) {
            p.setStock(nuevaCantidad);
            save();
        }
    }

    // ejecuta este main para crear stock.txt la primera vez, es importante hacer un run de esta clase antes de empezar
    public static void main(String[] args) {
        RepositorioStockEnTxt repo = new RepositorioStockEnTxt();
        repo.add("Raton", 10, 15.0);
        repo.add("Teclado", 8, 25.0);
        repo.add("Auriculares", 5, 40.0);
        repo.add("Alfombrilla", 12, 10.0);
        System.out.println("Fichero stock.txt creado con éxito. Productos cargados: " + repo.getAll().size());
    }
}