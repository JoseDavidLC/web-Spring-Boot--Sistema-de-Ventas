package com.pastasluciana.mvcjavaweb.commons.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OpenStreetMapService {
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper(); // Conversor JSON

    public List<String> obtenerDepartamentos() {
        String url = "https://raw.githubusercontent.com/marcovega/colombia-json/master/colombia.min.json";
        String jsonResponse = restTemplate.getForObject(url, String.class); // Obtener respuesta como String

        List<Map<String, Object>> departamentos;
        List<String> nombresDepartamentos = new ArrayList<>();

        try {
            departamentos = objectMapper.readValue(jsonResponse, new TypeReference<List<Map<String, Object>>>() {});
            for (Map<String, Object> departamento : departamentos) {
                nombresDepartamentos.add((String) departamento.get("departamento"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return nombresDepartamentos;
    }

    public List<String> obtenerCiudades(String departamento) {
        String url = "https://raw.githubusercontent.com/marcovega/colombia-json/master/colombia.min.json";
        String jsonResponse = restTemplate.getForObject(url, String.class);

        List<Map<String, Object>> departamentos;
        List<String> ciudades = new ArrayList<>();

        try {
            departamentos = objectMapper.readValue(jsonResponse, new TypeReference<List<Map<String, Object>>>() {});
            for (Map<String, Object> dep : departamentos) {
                if (dep.get("departamento").equals(departamento)) {
                    ciudades = (List<String>) dep.get("ciudades");
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ciudades;
    }

}

