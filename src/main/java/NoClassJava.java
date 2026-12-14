

static void main() {

 int[] numArr = {8, 3, 2, 7, 4};
 Arrays.stream(numArr).forEach(System.out::print);

 //insertion sort
 for (int idx = 0; idx < numArr.length; idx++) {
  var temp = numArr[idx];
  var idx2 = idx - 1;
  while (idx2 >= 0 && temp < numArr[idx2]) {

    numArr[idx2+1] = numArr[idx2];
    numArr[idx2] = temp;
    temp = numArr[idx2];
    idx2--;
  }

 }
 System.out.println();
 Arrays.stream(numArr).forEach(System.out::print);
}
//   8, 3, 2, 7, 4
//ONE  8 3
//     3 8
//temp
//
//TWO  3 8 2
//       2 8
//     2 3 8