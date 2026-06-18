const productImages = import.meta.glob("../assets/*", {
  eager: true,
  import: "default",
  query: "?url",
}) as Record<string, string>;

export const getProductImageSrc = (imagen: string): string => {
  const imageName = imagen.trim();

  if (!imageName) {
    return "";
  }

  if (imageName.startsWith("http://") || imageName.startsWith("https://")) {
    return imageName;
  }

  if (imageName.startsWith("/")) {
    return imageName;
  }

  return productImages[`../assets/${imageName}`] ?? "";
};
