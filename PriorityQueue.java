package scholarmatch.structures;

import scholarmatch.model.Applicant;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** Custom binary max-heap. Priority is illustrative, not an official scholarship ranking. */
public final class PriorityQueue {
    private final List<Applicant> heap=new ArrayList<>();
    public int size(){return heap.size();} public boolean isEmpty(){return heap.isEmpty();} public void clear(){heap.clear();}
    public void add(Applicant a){heap.add(a);siftUp(heap.size()-1);}
    public Applicant peek(){if(heap.isEmpty())throw new NoSuchElementException("No applicants in the priority heap.");return heap.get(0);}
    public Applicant remove(){Applicant top=peek();Applicant last=heap.remove(heap.size()-1);if(!heap.isEmpty()){heap.set(0,last);siftDown(0);}return top;}
    public List<Applicant> orderedSnapshot(){PriorityQueue copy=new PriorityQueue();copy.heap.addAll(heap);List<Applicant> out=new ArrayList<>();while(!copy.isEmpty())out.add(copy.remove());return out;}
    private void siftUp(int i){while(i>0){int p=(i-1)/2;if(compare(heap.get(i),heap.get(p))<=0)break;swap(i,p);i=p;}}
    private void siftDown(int i){while(true){int l=i*2+1,r=l+1,b=i;if(l<heap.size()&&compare(heap.get(l),heap.get(b))>0)b=l;if(r<heap.size()&&compare(heap.get(r),heap.get(b))>0)b=r;if(b==i)return;swap(i,b);i=b;}}
    private void swap(int a,int b){Applicant t=heap.get(a);heap.set(a,heap.get(b));heap.set(b,t);}
    private int compare(Applicant a,Applicant b){int rules=Integer.compare(ruleCount(a),ruleCount(b));if(rules!=0)return rules;int rating=Double.compare(a.getAcademicRating(),b.getAcademicRating());if(rating!=0)return rating;int income=Double.compare(b.getHouseholdIncome(),a.getHouseholdIncome());if(income!=0)return income;return b.getApplicantId().compareTo(a.getApplicantId());}
    private int ruleCount(Applicant a){int n=0;if(a.getAcademicRating()>=85)n++;if(a.getHouseholdIncome()<=250000)n++;return n;}
}
