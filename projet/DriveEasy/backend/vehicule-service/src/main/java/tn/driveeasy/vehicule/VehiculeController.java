package tn.driveeasy.vehicule;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.*; import java.util.concurrent.ConcurrentHashMap; import java.util.concurrent.atomic.AtomicLong;
import jakarta.annotation.PostConstruct; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/vehicules")
public class VehiculeController {
 private final Map<Long,Vehicule> data=new ConcurrentHashMap<>(); private final AtomicLong ids=new AtomicLong();
 public record Input(@NotBlank String immatriculation,@NotBlank String marque,@NotBlank String modele,@Min(1900) int annee,String couleur,@NotBlank String carburant,@NotBlank String boite,@Min(2) int nbPlaces,@Min(0) int kilometrage,@NotNull @DecimalMin("0.01") BigDecimal prixJournalier,String statut,String imageUrl){}
 @PostConstruct void seed(){
  create(new Input("TN-1042-A","Toyota","Corolla",2023,"Blanc","ESSENCE","AUTOMATIQUE",5,18200,new BigDecimal("145"),"DISPONIBLE","/assets/vehicles/toyota-corolla.jpg"));
  create(new Input("TN-2088-B","Renault","Clio",2022,"Gris","DIESEL","MANUELLE",5,26400,new BigDecimal("95"),"DISPONIBLE","/assets/vehicles/renault-clio.jpg"));
  create(new Input("TN-3391-C","Peugeot","3008",2024,"Noir","DIESEL","AUTOMATIQUE",5,9600,new BigDecimal("210"),"DISPONIBLE","/assets/vehicles/peugeot-3008.webp"));
  create(new Input("TN-4420-D","Fiat","500",2021,"Rouge","ESSENCE","MANUELLE",4,43800,new BigDecimal("78"),"DISPONIBLE","/assets/vehicles/fiat-500.jpg"));
  create(new Input("TN-5521-E","Volkswagen","Golf",2022,"Blanc","DIESEL","AUTOMATIQUE",5,17900,new BigDecimal("155"),"DISPONIBLE","/assets/vehicles/volkswagen-golf.webp"));
  create(new Input("TN-6634-F","Hyundai","Tucson",2023,"Bleu","HYBRIDE","AUTOMATIQUE",5,12300,new BigDecimal("220"),"DISPONIBLE","/assets/vehicles/hyundai-tucson.jpg"));
  create(new Input("TN-7745-G","Peugeot","208",2023,"Jaune","ESSENCE","MANUELLE",5,17800,new BigDecimal("108"),"DISPONIBLE","/assets/vehicles/peugeot-208.webp"));
  create(new Input("TN-8856-H","Dacia","Duster",2024,"Bleu","ESSENCE","MANUELLE",5,8500,new BigDecimal("168"),"DISPONIBLE","/assets/vehicles/dacia-duster.png"));
  create(new Input("TN-9967-J","Renault","Captur",2022,"Blanc","ESSENCE","AUTOMATIQUE",5,21400,new BigDecimal("138"),"DISPONIBLE","/assets/vehicles/renault-captur.jpg"));
  create(new Input("TN-1178-K","Toyota","Yaris",2022,"Bleu","HYBRIDE","AUTOMATIQUE",5,19500,new BigDecimal("115"),"DISPONIBLE","/assets/vehicles/toyota-yaris.jpg"));  create(new Input("TN-2289-L","Toyota","Corolla",2021,"Gris","ESSENCE","MANUELLE",5,35200,new BigDecimal("125"),"DISPONIBLE","/assets/vehicles/toyota-corolla.jpg"));
  create(new Input("TN-3301-M","Renault","Clio",2020,"Rouge","ESSENCE","MANUELLE",5,48700,new BigDecimal("82"),"DISPONIBLE","/assets/vehicles/renault-clio.jpg"));
  create(new Input("TN-4412-N","Peugeot","3008",2022,"Gris","DIESEL","MANUELLE",5,28600,new BigDecimal("178"),"DISPONIBLE","/assets/vehicles/peugeot-3008.webp"));
  create(new Input("TN-5533-P","Fiat","500",2023,"Blanc","ESSENCE","AUTOMATIQUE",4,12600,new BigDecimal("92"),"DISPONIBLE","/assets/vehicles/fiat-500.jpg"));
  create(new Input("TN-6654-R","Volkswagen","Golf",2021,"Bleu","ESSENCE","MANUELLE",5,31900,new BigDecimal("132"),"DISPONIBLE","/assets/vehicles/volkswagen-golf.webp"));
  create(new Input("TN-7765-S","Hyundai","Tucson",2022,"Blanc","DIESEL","AUTOMATIQUE",5,23100,new BigDecimal("195"),"DISPONIBLE","/assets/vehicles/hyundai-tucson.jpg"));
  create(new Input("TN-8876-T","Peugeot","208",2021,"Noir","DIESEL","MANUELLE",5,33800,new BigDecimal("88"),"DISPONIBLE","/assets/vehicles/peugeot-208.webp"));
  create(new Input("TN-9987-U","Dacia","Duster",2022,"Gris","DIESEL","MANUELLE",5,25700,new BigDecimal("142"),"DISPONIBLE","/assets/vehicles/dacia-duster.png"));
  create(new Input("TN-1198-V","Renault","Captur",2024,"Rouge","HYBRIDE","AUTOMATIQUE",5,7200,new BigDecimal("162"),"DISPONIBLE","/assets/vehicles/renault-captur.jpg"));
  create(new Input("TN-2219-W","Toyota","Yaris",2023,"Blanc","ESSENCE","MANUELLE",5,14400,new BigDecimal("105"),"DISPONIBLE","/assets/vehicles/toyota-yaris.jpg"));
 }
 @GetMapping List<Vehicule> all(@RequestParam(required=false) String carburant,@RequestParam(required=false) String statut,@RequestParam(required=false) BigDecimal prixMax){return data.values().stream().filter(v->carburant==null||v.carburant().equalsIgnoreCase(carburant)).filter(v->statut==null||v.statut().equalsIgnoreCase(statut)).filter(v->prixMax==null||v.prixJournalier().compareTo(prixMax)<=0).sorted(Comparator.comparing(Vehicule::id)).toList();}
 @GetMapping("/disponibles") List<Vehicule> available(@RequestParam(required=false) LocalDate dateDebut,@RequestParam(required=false) LocalDate dateFin){return all(null,"DISPONIBLE",null);}
 @GetMapping("/{id}") Vehicule one(@PathVariable long id){return get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) Vehicule create(@Valid @RequestBody Input in){if(in.annee()>LocalDate.now().getYear())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Année future"); if(data.values().stream().anyMatch(v->v.immatriculation().equalsIgnoreCase(in.immatriculation())))throw new ResponseStatusException(HttpStatus.CONFLICT,"Immatriculation déjà utilisée"); long id=ids.incrementAndGet(); Vehicule v=from(id,in); data.put(id,v); return v;}
 @PutMapping("/{id}") Vehicule update(@PathVariable long id,@Valid @RequestBody Input in){Vehicule old=get(id); if(data.values().stream().anyMatch(v->!v.id().equals(id)&&v.immatriculation().equalsIgnoreCase(in.immatriculation())))throw new ResponseStatusException(HttpStatus.CONFLICT,"Immatriculation déjà utilisée"); Vehicule v=from(id,in);data.put(id,v);return v;}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable long id){Vehicule v=get(id);if(v.statut().equals("LOUE"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Véhicule actuellement loué");data.remove(id);}
 @PatchMapping("/{id}/statut") Vehicule status(@PathVariable long id,@RequestBody Map<String,String> body){Vehicule v=get(id);String s=body.getOrDefault("statut","").toUpperCase();if(!Set.of("DISPONIBLE","LOUE","MAINTENANCE").contains(s))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Statut invalide");v=new Vehicule(v.id(),v.immatriculation(),v.marque(),v.modele(),v.annee(),v.couleur(),v.carburant(),v.boite(),v.nbPlaces(),v.kilometrage(),v.prixJournalier(),s,v.imageUrl());data.put(id,v);return v;}
 private Vehicule get(long id){Vehicule v=data.get(id);if(v==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Véhicule introuvable");return v;}
 private Vehicule from(long id,Input x){String s=x.statut()==null?"DISPONIBLE":x.statut().toUpperCase();if(!Set.of("DISPONIBLE","LOUE","MAINTENANCE").contains(s))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Statut invalide");return new Vehicule(id,x.immatriculation().toUpperCase(),x.marque(),x.modele(),x.annee(),x.couleur(),x.carburant().toUpperCase(),x.boite().toUpperCase(),x.nbPlaces(),x.kilometrage(),x.prixJournalier(),s,x.imageUrl());}
}
