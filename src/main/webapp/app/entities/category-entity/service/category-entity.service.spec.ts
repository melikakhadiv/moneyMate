import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { ICategoryEntity } from '../category-entity.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../category-entity.test-samples';

import { CategoryEntityService } from './category-entity.service';

const requireRestSample: ICategoryEntity = {
  ...sampleWithRequiredData,
};

describe('CategoryEntity Service', () => {
  let service: CategoryEntityService;
  let httpMock: HttpTestingController;
  let expectedResult: ICategoryEntity | ICategoryEntity[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(CategoryEntityService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a CategoryEntity', () => {
      const categoryEntity = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(categoryEntity).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a CategoryEntity', () => {
      const categoryEntity = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(categoryEntity).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a CategoryEntity', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of CategoryEntity', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a CategoryEntity', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addCategoryEntityToCollectionIfMissing', () => {
      it('should add a CategoryEntity to an empty array', () => {
        const categoryEntity: ICategoryEntity = sampleWithRequiredData;
        expectedResult = service.addCategoryEntityToCollectionIfMissing([], categoryEntity);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(categoryEntity);
      });

      it('should not add a CategoryEntity to an array that contains it', () => {
        const categoryEntity: ICategoryEntity = sampleWithRequiredData;
        const categoryEntityCollection: ICategoryEntity[] = [
          {
            ...categoryEntity,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addCategoryEntityToCollectionIfMissing(categoryEntityCollection, categoryEntity);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a CategoryEntity to an array that doesn't contain it", () => {
        const categoryEntity: ICategoryEntity = sampleWithRequiredData;
        const categoryEntityCollection: ICategoryEntity[] = [sampleWithPartialData];
        expectedResult = service.addCategoryEntityToCollectionIfMissing(categoryEntityCollection, categoryEntity);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(categoryEntity);
      });

      it('should add only unique CategoryEntity to an array', () => {
        const categoryEntityArray: ICategoryEntity[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const categoryEntityCollection: ICategoryEntity[] = [sampleWithRequiredData];
        expectedResult = service.addCategoryEntityToCollectionIfMissing(categoryEntityCollection, ...categoryEntityArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const categoryEntity: ICategoryEntity = sampleWithRequiredData;
        const categoryEntity2: ICategoryEntity = sampleWithPartialData;
        expectedResult = service.addCategoryEntityToCollectionIfMissing([], categoryEntity, categoryEntity2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(categoryEntity);
        expect(expectedResult).toContain(categoryEntity2);
      });

      it('should accept null and undefined values', () => {
        const categoryEntity: ICategoryEntity = sampleWithRequiredData;
        expectedResult = service.addCategoryEntityToCollectionIfMissing([], null, categoryEntity, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(categoryEntity);
      });

      it('should return initial array if no CategoryEntity is added', () => {
        const categoryEntityCollection: ICategoryEntity[] = [sampleWithRequiredData];
        expectedResult = service.addCategoryEntityToCollectionIfMissing(categoryEntityCollection, undefined, null);
        expect(expectedResult).toEqual(categoryEntityCollection);
      });
    });

    describe('compareCategoryEntity', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareCategoryEntity(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 24606 };
        const entity2 = null;

        const compareResult1 = service.compareCategoryEntity(entity1, entity2);
        const compareResult2 = service.compareCategoryEntity(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 24606 };
        const entity2 = { id: 17885 };

        const compareResult1 = service.compareCategoryEntity(entity1, entity2);
        const compareResult2 = service.compareCategoryEntity(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 24606 };
        const entity2 = { id: 24606 };

        const compareResult1 = service.compareCategoryEntity(entity1, entity2);
        const compareResult2 = service.compareCategoryEntity(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
