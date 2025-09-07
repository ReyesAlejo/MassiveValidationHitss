package com.example.ApiRestSB.controller;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flipkart.zjsonpatch.JsonDiff;

@Controller
public class ApiRestSbApplicationController {

	@RequestMapping("/main")
	public String index() {
		return "main";
	}

	@RequestMapping(value = "/test", method = RequestMethod.POST)
	public String test(@RequestParam("jsonAntes") MultipartFile jsonAntes,
			@RequestParam("jsonDespues") MultipartFile jsonDespues, Map<String, Object> model) throws IOException {

		List<String> mensajes = new ArrayList();

		File jsonAntesFile = convert(jsonAntes);
		File jsonDespuesFile = convert(jsonDespues);

		ObjectMapper mapper = new ObjectMapper();

		JsonFactory factory = mapper.getJsonFactory();

		JsonParser jp = factory.createJsonParser(jsonAntesFile);// AZURE ANTES
		JsonParser jp2 = factory.createJsonParser(jsonDespuesFile);// AZURE DESPUES

		JsonNode beforeNode = mapper.readTree(jp);
		JsonNode afterNode = mapper.readTree(jp2);

		JsonNode patchDespues = JsonDiff.asJson(beforeNode, afterNode);

		for (int i = 0; i < patchDespues.size(); i++) {
			String mensaje = null;
			if (patchDespues.get(i).get("op").asText().equals("remove")) {
				mensaje = "Se ha removido o eliminado un parámetro dentro del objeto: "
						+ patchDespues.get(i).get("path");
			} else if (patchDespues.get(i).get("op").asText().equals("replace")) {
				mensaje = "Se ha actualizado o reemplazado el valor de un parámetro dentro del objeto: "
						+ patchDespues.get(i).get("path");

			}

			mensajes.add(mensaje);

			System.out.println(mensaje);

		}
		
	    model.put("noCoincidencias", mensajes);


		return "main";
	}

	public static File convert(MultipartFile file) throws IOException {
		File convFile = new File(file.getOriginalFilename());
		convFile.createNewFile();
		FileOutputStream fos = new FileOutputStream(convFile);
		fos.write(file.getBytes());
		fos.close();
		return convFile;
	}

}