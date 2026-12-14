

import com.ganesh.practice.dsa.a2_sorting.SortingHelper;

static void main() {

    int[] numArr = SortingHelper.getIntArray(10000);
    SortingHelper.printArray(numArr);
    long startTime = SortingHelper.logTime("Start time");

    //Bubble sort
    for (int idx = 0; idx < numArr.length-1; idx++) {
        var swap = false;
        for (int idx2 = 0; idx2< numArr.length-idx-1; idx2++) {
           if(numArr[idx2] > numArr[idx2+1]) {
               swap = true;
               var temp = numArr[idx2 + 1];
               numArr[idx2 + 1] = numArr[idx2];
               numArr[idx2] = temp;
           }
        }
       // SortingHelper.printArray(numArr);
        if(!swap){

            System.out.println("Came out");
            break;
        }

    }
    long endTime = SortingHelper.logTime("End Time");
    SortingHelper.printArray(numArr);
   System.out.println("\nTook "+(endTime-startTime)+"ms ");
}

//   8, 3, 2, 7, 4
//ONE  8 3
//     3 8
//temp
//
//TWO  3 8 2
//       2 8
//     2 3 8



