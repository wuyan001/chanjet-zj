export const RoleTags = {
  ADMIN: "admin",
  WORKER: "worker",
  LANS: "lans",
  DRIVER: "driver"
};

export const convertFjColumn = row => {
  if (row.hasDoubleUnit) {
    if (row.actualQuantity == 0.0) {
      return "";
    }

    //1.找出称重单位
    const transUomName = row.transUomName.toLowerCase();
    if (
      transUomName.includes("克") ||
      transUomName.includes("g") ||
      transUomName.includes("斤")
    ) {
      return (
        row.actualQuantity +
        row.trans2UomName +
        " " +
        row.actualWeight +
        row.transUomName
      );
    } else {
      return (
        row.actualQuantity +
        row.transUomName +
        " " +
        row.actualWeight +
        row.trans2UomName
      );
    }
  } else {
    if (row.isWeigh) {
      if (row.actualWeight == 0.0) {
        return "";
      }
      return row.actualWeight + row.transUomName;
    } else {
      if (row.actualQuantity == 0.0) {
        return "";
      }
      return row.actualQuantity + row.transUomName;
    }
  }
};
