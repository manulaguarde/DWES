package org.goya.daw2.dwes.d4_ud3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class ControladorWeb {
	
	
    private RepositorioStockEnTxt repositorioStock = new RepositorioStockEnTxt();
    
	@GetMapping("/")
	public String inicio() {

		return "bienvenida";
	}
	
	@PostMapping("/entrar")
	public String entrada(@RequestParam("nombre") String nombre, HttpSession sesion, Model modelo) {
		
		if(nombre ==null || nombre.trim().isEmpty()) {
			return "redirect:/";
		}
		
		modelo.addAttribute("usuario", nombre);
		sesion.setAttribute("usuario", nombre);
		
		//creo un carrito vacío y lo añado a la sesión
		Map<String, Integer> carrito=new HashMap<>();
		sesion.setAttribute("carrito", carrito);
		
		return "redirect:/tienda";
		
	}
	
	@GetMapping("/tienda")
	public String muestraTienda(HttpSession sesion, Model modelo) {
		String usuario = (String) sesion.getAttribute("usuario");
		
		if(usuario==null || usuario.trim().isEmpty()) {
			return "redirect:/";
		}
		
		//traigo el carrito de la sesion vacío
		Map<String, Integer> carrito = (Map<String, Integer>) sesion.getAttribute("carrito");
		
		//en caso que no exista creo uno vacío
        if (carrito == null) {
            carrito = new HashMap<>();
            sesion.setAttribute("carrito", carrito);
        }
		
       
		modelo.addAttribute("usuario", usuario);
		modelo.addAttribute("carrito", carrito);
		modelo.addAttribute("totalProvisional", 0.0);
		modelo.addAttribute("productos", repositorioStock.getAll().values());
		
		return "tienda";
	}
	
	@PostMapping("/actualizarCarrito")
	public String actualizaCarrito(@RequestParam Map<String, String> parametrosFormulario, HttpSession sesion,
			Model modelo) {
		
		//siempre compruebo que haya un usuario, para que la url /actualizar
		String usuario=(String) sesion.getAttribute("usuario");
		
		if(usuario==null || usuario.trim().isEmpty()) {
			return "redirect:/";
		}
		
		Map<String, Integer> carrito = (Map<String, Integer>) sesion.getAttribute("carrito");
        if (carrito == null) {
            carrito = new HashMap<>();
            sesion.setAttribute("carrito", carrito);
        }
        
        List<String> avisos = new ArrayList<>();
        
        for (Producto prod : repositorioStock.getAll().values()) {
        	
        	String cantidadTexto=parametrosFormulario.get("cant_"+prod.getNombre());
        	int cantidad=0;
        	if(cantidadTexto!=null && !cantidadTexto.isBlank()) {
        		cantidad=Integer.parseInt(cantidadTexto);
        		
        	}
        	
        	if(cantidad<=0) {
        		cantidad=0;
        	}
        	if(cantidad>prod.getStock()) {
        		cantidad=prod.getStock();
        		avisos.add("El producto: "+prod.getNombre()+" no tiene suficiente stock");
        	}
        	
        	carrito.put(prod.getNombre(), cantidad);
        	

        }
    	modelo.addAttribute("usuario", usuario);
    	modelo.addAttribute("carrito", carrito);
    	modelo.addAttribute("avisos", avisos);
    	modelo.addAttribute("totalProvisional",calcularTotal(carrito));
    	modelo.addAttribute("productos", repositorioStock.getAll().values());
		
		return "tienda";
	}
	
	private double calcularTotal(Map<String,Integer>carrito) {
		double total=0;
		for (Producto prod : repositorioStock.getAll().values()) {
            int cant = carrito.getOrDefault(prod.getNombre(), 0);
            total += cant * prod.getPrecio();
        }
		return total;
	}
	
	@PostMapping("/finalizarCompra")
	public String finalizarCompra(HttpSession sesion, Model modelo) {
		
		String usuario=(String) sesion.getAttribute("usuario");
		List<String> avisos=new ArrayList<>();
		
		if(usuario==null || usuario.trim().isEmpty()) {
			return "redirect:/";
		}
		
		Map<String, Integer> carrito = (Map<String, Integer>) sesion.getAttribute("carrito");
		if(carrito == null || calcularTotal(carrito)==0) {
			avisos.add("No has elegido nada");
		}
		

		
		for (Producto prod : repositorioStock.getAll().values()) {
			
  
			int cantidadEnCarrito = carrito.getOrDefault(prod.getNombre(),0);
			
			if(cantidadEnCarrito>prod.getStock()) {
				
				avisos.add("No hay suficiente stock de: "+prod.getNombre()); 
				
			}
		}
		
		if(!avisos.isEmpty()) {
			modelo.addAttribute("avisos", avisos);
			modelo.addAttribute("carrito",carrito);
			modelo.addAttribute("usuario", usuario);
			modelo.addAttribute("totalProvisional",calcularTotal(carrito));
        	modelo.addAttribute("productos", repositorioStock.getAll().values());
        	
        	return "tienda";
		}
		
		for(Producto prod : repositorioStock.getAll().values()) {
			
			int cantidad= carrito.getOrDefault(prod.getNombre(), 0);
			
			if(cantidad>0) {
				repositorioStock.modifyStock(prod.getNombre(), prod.getStock()-cantidad);
			}
		}
		avisos.add("Compra realizada con éxito");
		modelo.addAttribute("totalCompra", calcularTotal(carrito));
		carrito.clear();
		
		modelo.addAttribute("avisos",avisos);
		modelo.addAttribute("carrito",carrito);
		modelo.addAttribute("usuario", usuario);
		modelo.addAttribute("totalProvisional",0.0);
		modelo.addAttribute("productos", repositorioStock.getAll().values());
		
		return "compraFinalizada";
	}

}
