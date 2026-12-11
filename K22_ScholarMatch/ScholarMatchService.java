package scholarmatch.service;

import scholarmatch.model.Applicant;
import scholarmatch.structures.*;
import java.util.List;
import java.util.NoSuchElementException;

/** Coordinates validation and updates across ScholarMatch's custom data structures. */
public final class ScholarMatchService {
    private final DynamicArray<Applicant> applicants=new DynamicArray<>();
    private final ApplicantHashTable index=new ApplicantHashTable();
    private final CircularQueue<String> queue=new CircularQueue<>();
    private final UndoStack<Applicant> undo=new UndoStack<>();
    private final GpaBinarySearchTree ratingTree=new GpaBinarySearchTree();
    private final PriorityQueue priorityQueue=new PriorityQueue();

    public void addApplicant(String id,String name,String school,String year,double rating,double income){
        Applicant applicant=new Applicant(id,name,school,year,rating,income);
        if(index.containsKey(applicant.getApplicantId()))throw new IllegalArgumentException("Applicant ID already exists. IDs are case-sensitive after trimming.");
        applicants.add(applicant); index.put(applicant.getApplicantId(),applicant); rebuildDerivedStructures();
    }
    public Applicant find(String id){if(id==null||id.trim().isEmpty())throw new IllegalArgumentException("Enter an Applicant ID to search.");return index.get(id.trim());}
    public Applicant deleteAt(int position){Applicant removed=applicants.removeAt(position);index.remove(removed.getApplicantId());undo.push(removed);rebuildDerivedStructures();return removed;}
    public Applicant undoDelete(){
        Applicant candidate=undo.peek();
        if(index.containsKey(candidate.getApplicantId()))throw new IllegalStateException("Cannot restore: this Applicant ID is already in use. The deleted record remains in the undo stack.");
        candidate=undo.pop(); applicants.add(candidate);index.put(candidate.getApplicantId(),candidate);rebuildDerivedStructures();return candidate;
    }
    public void enqueue(String id){Applicant a=find(id);if(a==null)throw new IllegalArgumentException("Applicant ID was not found. Register the applicant before enqueueing.");queue.enqueue(a.getApplicantId());}
    public Applicant processNext(){String id=queue.dequeue();Applicant a=index.get(id);if(a==null)throw new NoSuchElementException("Queued ID " + id + " no longer exists in the active applicant records.");return a;}
    public String screeningExplanation(Applicant a){
        boolean academic=a.getAcademicRating()>=85, income=a.getHouseholdIncome()<=250000;
        return "SAMPLE SCREENING (NOT OFFICIAL)\n\n"+a.getName()+" ["+a.getApplicantId()+"]\n"+
            "Academic rating: "+a.getAcademicRating()+" — "+(academic?"PASS":"NOT MET")+" (sample rule: at least 85/100)\n"+
            "Annual household income: "+String.format("PHP %,.2f",a.getHouseholdIncome())+" — "+(income?"PASS":"NOT MET")+" (sample rule: not over PHP 250,000)\n\n"+
            "Result: "+(academic&&income?"Both sample conditions are satisfied.":"One or more sample conditions are not satisfied.")+"\n"+
            "These fixed values are classroom placeholders, not CHED, UniFAST, UNO-R, or provider rules. This result is not an eligibility or award decision.";
    }
    public List<Applicant> applicants(){return applicants.snapshot();}
    public List<Applicant> ascendingRating(){return ratingTree.inOrder();}
    public List<Applicant> priorityOrder(){return priorityQueue.orderedSnapshot();}
    public List<String> queueSnapshot(){return queue.snapshot();}
    public int applicantCount(){return applicants.size();}
    public int queueCount(){return queue.size();}
    public int undoCount(){return undo.size();}
    public int hashCapacity(){return index.capacity();}
    public double hashLoadFactor(){return index.loadFactor();}
    public int hashCount(){return index.size();}
    public int arrayCapacity(){return applicants.capacity();}
    public int queueCapacity(){return queue.capacity();}
    public int heapCount(){return priorityQueue.size();}
    private void rebuildDerivedStructures(){ratingTree.clear();priorityQueue.clear();for(Applicant a:applicants){ratingTree.insert(a);priorityQueue.add(a);}}
    public void loadDemoData(){
        if(!applicants.isEmpty())throw new IllegalStateException("Demo data can only be loaded when the applicant list is empty.");
        addApplicant("SM-1001","Alyssa Reyes","UNO-R","1st Year",92,180000);
        addApplicant("SM-1002","Marco Santos","Bacolod City College","2nd Year",86,275000);
        addApplicant("SM-1003","Bianca Cruz","UNO-R","3rd Year",84,120000);
        addApplicant("SM-1004","Noah Dela Cruz","Carlos Hilado Memorial State University","4th Year",95,240000);
        addApplicant("SM-1005","Ella Mendoza","UNO-R","2nd Year",88,310000);
    }
}
