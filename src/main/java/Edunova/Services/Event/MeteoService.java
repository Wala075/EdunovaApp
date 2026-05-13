package Edunova.Services.Event;

/** Service météo — retourne des données statiques pour Tunis. */
public class MeteoService {
    public String getTemperature() { return "28°C"; }
    public String getHumidite()    { return "55%"; }
    public String getVent()        { return "15 km/h"; }
    public String getEmoji()       { return "☀"; }
}
