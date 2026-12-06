package com.example.backenBD.util;
import java.util.*;
import java.text.Normalizer;
public class AsignaturaValidator {
 public static String norm(String s) { return Normalizer.normalize(s.trim(),Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).replaceAll("\\s+", " "); }
 public static boolean curso(String s) { return s.matches("([1-8]° Básico|[1-4]° Medio) [AB]"); }
 public static boolean valida(String s,String curso) {
  var a=new ArrayList<>(List.of("Historia y Geografía","Matemáticas","Lenguaje y Comunicación","Ciencias Naturales","Inglés","Educación Física","Artes Visuales","Música","Tecnología","Orientación","Religión"));
  if(curso.contains("Medio")) a.addAll(List.of("Física","Química","Biología"));
  if(curso.matches("[34]° Medio [AB]")) a.addAll(List.of("Filosofía","Educación Ciudadana","Ciencias para la Ciudadanía","Probabilidades y Estadística","Economía"));
  return a.stream().anyMatch(x->norm(x).equals(norm(s)));
 }
}
