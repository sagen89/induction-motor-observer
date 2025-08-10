package org.observer.dto.predict;

import lombok.Data;


@Data
public class PredictRequestBody {


//   private String[] columns;

   private Object[][] predictData;

}
